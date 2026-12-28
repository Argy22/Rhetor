package dev.tinyasr.app;

import android.Manifest;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Arrays;

/** Voice-only IME frontend. The existing recognition service owns audio, ASR and LID. */
@android.annotation.SuppressLint("InlinedApi") // Only constant extra keys/values are used below API 34.
public class VoiceInputService extends InputMethodService {
    @Override protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(InterfaceLanguage.localized(base));
    }

    private final Handler main = new Handler(Looper.getMainLooper());
    private Dropdown language;
    private boolean opened;
    private android.content.Context panelContext;
    private String panelCode;

    private String panelString(int id, Object... args) {
        android.content.Context ctx = panelContext == null ? this : panelContext;
        return args.length == 0 ? ctx.getString(id) : ctx.getString(id, args);
    }

    private CharSequence actionText(EditorInfo info) {
        int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
        if (info.actionLabel != null && info.actionLabel.length() > 0) {
            // Preserve custom commands issued by an editor, localize standard ones.
            String label = info.actionLabel.toString().trim().toLowerCase(java.util.Locale.ROOT);
            switch (label) {
                case "search": case "αναζήτηση": return panelString(R.string.ime_search);
                case "send": case "αποστολή": return panelString(R.string.ime_send);
                case "go": case "μετάβαση": return panelString(R.string.ime_go);
                case "next": case "επόμενο": return panelString(R.string.ime_next);
                case "previous": case "προηγούμενο": return panelString(R.string.ime_previous);
                case "done": case "τέλος": return panelString(R.string.ime_done);
                default: return info.actionLabel;
            }
        }
        switch (action) {
            case EditorInfo.IME_ACTION_SEARCH: return panelString(R.string.ime_search);
            case EditorInfo.IME_ACTION_GO: return panelString(R.string.ime_go);
            case EditorInfo.IME_ACTION_SEND: return panelString(R.string.ime_send);
            case EditorInfo.IME_ACTION_NEXT: return panelString(R.string.ime_next);
            case EditorInfo.IME_ACTION_PREVIOUS: return panelString(R.string.ime_previous);
            case EditorInfo.IME_ACTION_DONE: return panelString(R.string.ime_done);
            default: return panelString(R.string.voice_enter);
        }
    }

    private String punctuate(String text) {
        return SpokenPunctuation.format(text, language.selectedPosition(), PunctuationSettings.mode(this), NumberSettings.mode(this));
    }

    private void formatMenu(View anchor, boolean numbers) {
        androidx.appcompat.widget.PopupMenu popup = new androidx.appcompat.widget.PopupMenu(panelContext, anchor);
        String[] items = panelContext.getResources().getStringArray(numbers ? R.array.number_options : R.array.spoken_options);
        int selected = numbers ? NumberSettings.mode(this) : PunctuationSettings.mode(this);
        for (int i=0; i<items.length; i++) popup.getMenu().add(1, i+1, i, items[i]);
        popup.getMenu().setGroupCheckable(1, true, true);
        popup.getMenu().findItem(selected+1).setChecked(true);
        popup.setOnMenuItemClickListener(item -> {
            if (numbers) NumberSettings.save(this, item.getItemId()-1);
            else PunctuationSettings.save(this, item.getItemId()-1);
            return true;
        });
        popup.show();
    }

    private Button start, cancel, copy, backspace, space, enter, more, setup;
    private TextView status, preview;
    private boolean repeated;
    private final Runnable repeatDelete = new Runnable() {
        @Override public void run() {
            repeated = true; edit(R.id.imeBackspace);
            if (backspace.isPressed() && backspace.isEnabled()) main.postDelayed(this, 50);
        }
    };
    private SpeechRecognizer recognizer;
    private Binding active;
    private long editorEpoch;
    private boolean listening;
    private boolean sensitive, needsSetup;

    /** Ties a result to the original editor; cancellation also rejects late callbacks. */
    static final class Binding {
        final InputConnection connection;
        final long epoch;
        boolean valid = true, switchKeyboard;
        Binding(InputConnection connection, long epoch) { this.connection = connection; this.epoch = epoch; }
        boolean accepts(InputConnection current, long currentEpoch) {
            return valid && connection != null && connection == current && epoch == currentEpoch;
        }
    }

    static boolean sensitive(int type) {
        int kind = type & InputType.TYPE_MASK_CLASS, variation = type & InputType.TYPE_MASK_VARIATION;
        return kind == InputType.TYPE_NULL || kind == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
                || kind == InputType.TYPE_CLASS_TEXT && (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD);
    }

    @Override public View onCreateInputView() {
        panelCode = InterfaceLanguage.keyboardCode(this);
        panelContext = InterfaceLanguage.keyboardContext(this, panelCode);
        android.content.Context themed = panelContext;
        View view = getLayoutInflater().cloneInContext(themed).inflate(R.layout.voice_input, new android.widget.FrameLayout(themed), false);
        if (Build.VERSION.SDK_INT >= 26) {
            // Android 15+ draws the bar transparent over the keyboard, so the color only matters before it.
            if (Build.VERSION.SDK_INT < 35) getWindow().getWindow().setNavigationBarColor(getColor(R.color.surface));
            androidx.core.view.WindowCompat.getInsetsController(getWindow().getWindow(), view).setAppearanceLightNavigationBars(
                    (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) != android.content.res.Configuration.UI_MODE_NIGHT_YES);
        }
        androidx.core.view.ViewCompat.setAccessibilityPaneTitle(view, panelString(R.string.voice_ime_name));
        language = new Dropdown(view.findViewById(R.id.imeLanguageLayout), view.findViewById(R.id.imeLanguage), position -> {});
        start = view.findViewById(R.id.imeStart);
        cancel = view.findViewById(R.id.imeCancel);
        copy = view.findViewById(R.id.imeCopy);
        backspace = view.findViewById(R.id.imeBackspace);
        space = view.findViewById(R.id.imeSpace);
        enter = view.findViewById(R.id.imeEnter);
        more = view.findViewById(R.id.imeMore);
        setup = view.findViewById(R.id.imeSetup);
        for (Button key : new Button[]{backspace, space, enter}) key.setOnClickListener(v -> {
            if (v == backspace && repeated) { repeated = false; return; } // the hold already deleted
            edit(v.getId());
        });
        // Holding Backspace repeats; plain taps and TalkBack activation still go through onClick.
        backspace.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) { repeated = false; main.postDelayed(repeatDelete, 400); }
            else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) main.removeCallbacks(repeatDelete);
            return false;
        });
        copy.setOnClickListener(v -> copyPreview());
        status = view.findViewById(R.id.imeStatus);
        preview = view.findViewById(R.id.imePreview);
        // Keep the newest words visible as dictation grows; older lines stay reachable by scrolling.
        preview.setMovementMethod(new android.text.method.ScrollingMovementMethod());
        preview.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(android.text.Editable s) { preview.post(() -> preview.bringPointIntoView(preview.length())); }
        });
        ArrayList<String> labels = new ArrayList<>(Arrays.asList(panelContext.getResources().getStringArray(R.array.voice_languages)));
        language.setItems(labels);
        android.content.SharedPreferences saved = getSharedPreferences("tinyasr", MODE_PRIVATE);
        // Old positions: English=0, Arabic=1, Auto=2, Greek=3.
        int last = saved.getInt("ime_language", 3);
        language.setSelection(last == 0 || last == 2 ? last : 1);
        start.setOnClickListener(v -> { if (active == null) begin(); else if (listening) finishListening(); });
        cancel.setOnClickListener(v -> { abort(); render(panelString(R.string.voice_cancelled)); });
        View keyboard = view.findViewById(R.id.imeKeyboard);
        keyboard.setOnClickListener(v -> requestKeyboard());
        androidx.appcompat.widget.TooltipCompat.setTooltipText(keyboard, panelString(R.string.voice_keyboard));
        androidx.appcompat.widget.TooltipCompat.setTooltipText(backspace, panelString(R.string.voice_backspace));
        androidx.appcompat.widget.TooltipCompat.setTooltipText(more, panelString(R.string.voice_options));
        setup.setOnClickListener(v -> openSetup());
        more.setOnClickListener(v -> {
            androidx.appcompat.widget.PopupMenu menu = new androidx.appcompat.widget.PopupMenu(panelContext, v);
            menu.getMenuInflater().inflate(R.menu.voice_input, menu.getMenu());
            android.content.SharedPreferences prefs = getSharedPreferences("tinyasr", MODE_PRIVATE);
            boolean enabled = prefs.getBoolean("ime_auto_start", false);
            android.view.MenuItem toggle = menu.getMenu().add(panelString(R.string.auto_start));
            android.view.MenuItem punctuation = menu.getMenu().add(panelString(R.string.spoken_punctuation));
            android.view.MenuItem numbers = menu.getMenu().add(panelString(R.string.number_style));
            toggle.setCheckable(true).setChecked(enabled);
            menu.setOnMenuItemClickListener(item -> {
                if (item == toggle) {
                    prefs.edit().putBoolean("ime_auto_start", !enabled).apply();
                } else if (item == punctuation || item == numbers) {
                    v.post(() -> { if (v.isAttachedToWindow() && isInputViewShown()) formatMenu(v, item == numbers); });
                } else openSetup();
                return true;
            });
            menu.show();
        });
        // Keep keys clear of system IME buttons even when the window reports no bottom inset.
        final int bottomPadding = view.getPaddingBottom();
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.navigationBars()
                    | androidx.core.view.WindowInsetsCompat.Type.displayCutout());
            int padding = (int) (12 * getResources().getDisplayMetrics().density);
            v.setPadding(padding + bars.left, padding, padding + bars.right, Math.max(bottomPadding, padding + bars.bottom));
            return insets;
        });
        render(panelString(sensitive ? R.string.voice_sensitive : R.string.voice_idle));
        return view;
    }

    @Override public boolean onEvaluateFullscreenMode() { return false; }

    @Override public void onStartInput(EditorInfo editor, boolean restarting) {
        abort(); editorEpoch++; sensitive = editor == null || sensitive(editor.inputType);
        super.onStartInput(editor, restarting);
        render(panelString(sensitive ? R.string.voice_sensitive : R.string.voice_idle));
    }

    @Override public void onStartInputView(EditorInfo editor, boolean restarting) {
        super.onStartInputView(editor, restarting);
        if (!InterfaceLanguage.keyboardCode(this).equals(panelCode) && active == null && !pendingText()) {
            main.removeCallbacks(repeatDelete);
            setInputView(onCreateInputView());
        }
        boolean first = !opened;
        opened = true;
        if (first && !restarting && !sensitive && active == null && !pendingText()
                && getSharedPreferences("tinyasr", MODE_PRIVATE).getBoolean("ime_auto_start", false)) {
            long epoch = editorEpoch;
            InputConnection target = getCurrentInputConnection();
            main.post(() -> {
                if (opened && epoch == editorEpoch && target != null && target == getCurrentInputConnection()
                        && active == null && !pendingText() && !sensitive && isInputViewShown()) begin();
            });
        }
        render(panelString(sensitive ? R.string.voice_sensitive : R.string.voice_idle));
    }

    @Override public void onFinishInputView(boolean finishingInput) { editorEpoch++; abort(); super.onFinishInputView(finishingInput); }
    @Override public void onFinishInput() { abort(); editorEpoch++; super.onFinishInput(); }
    @Override public void onWindowHidden() { opened = false; main.removeCallbacks(repeatDelete); abort(); super.onWindowHidden(); }
    @Override public void onDestroy() { abort(); super.onDestroy(); }
    @Override public void onUpdateSelection(int oldStart, int oldEnd, int newStart, int newEnd, int candidatesStart, int candidatesEnd) {
        super.onUpdateSelection(oldStart, oldEnd, newStart, newEnd, candidatesStart, candidatesEnd);
        if (active != null && (oldStart != newStart || oldEnd != newEnd)) {
            abort(); render(panelString(R.string.voice_editor_changed));
        }
    }

    private boolean current(Binding request) {
        return active == request && isInputViewShown() && !sensitive && request.accepts(getCurrentInputConnection(), editorEpoch);
    }

    private void begin() {
        if (sensitive || !isInputViewShown() || getCurrentInputConnection() == null) return;
        if (pendingText()) { render(panelString(R.string.voice_pending_text)); return; }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            needsSetup = true; render(panelString(R.string.voice_permission)); return;
        }
        int choice = language.selectedPosition();
        getSharedPreferences("tinyasr", MODE_PRIVATE).edit().putInt("ime_language", choice).apply();
        preview.setText(""); needsSetup = false;
        Binding request = new Binding(getCurrentInputConnection(), editorEpoch);
        active = request;
        render(panelString(R.string.voice_preparing));
        if (choice != 2) { listen(request, choice == 1 ? "el" : "en", false); return; }
        NativeWatch.io.execute(() -> {
            try {
            java.util.List<ModelCatalog.Pack> packs = ModelStore.catalog(this);
            String tag = ModelCatalog.select(packs, "el") != null ? "el" : "en";
            main.post(() -> { if (current(request)) listen(request, tag, true); });
            } catch (RuntimeException error) {
                main.post(() -> { if (current(request)) recognitionError(SpeechRecognizer.ERROR_CLIENT); });
            }
        });
    }

    RecognitionListener listener(Binding request) {
        return new RecognitionListener() {
                public void onReadyForSpeech(Bundle p) {
                    if (!current(request)) return;
                    listening = true;
                    if (request.switchKeyboard) finishListening();
                    else render(panelString(R.string.voice_listening));
                }
                public void onBeginningOfSpeech() { }
                public void onRmsChanged(float rms) { }
                public void onBufferReceived(byte[] buffer) { }
                public void onEndOfSpeech() { if (current(request)) { listening = false; render(panelString(request.switchKeyboard ? R.string.voice_switch_finishing : R.string.voice_finishing)); } }
                public void onError(int error) {
                    if (current(request)) recognitionError(error);
                }
                public void onResults(Bundle result) {
                    if (!current(request)) return;
                    ArrayList<String> values = result == null ? null : result.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    String text = values == null || values.isEmpty() ? "" : punctuate(values.get(0));
                    if (text == null || (text.trim().isEmpty() && !text.contains("\n"))) { recognitionError(SpeechRecognizer.ERROR_NO_MATCH); return; }
                    InputConnection editor = request.connection;
                    abort(); // Reject further callbacks before changing the editor selection.
                    boolean inserted = false;
                    try {
                    CharSequence selected = editor.getSelectedText(0), before = editor.getTextBeforeCursor(1, 0);
                    String prefix = (selected == null || selected.length() == 0) && before != null && before.length() > 0
                            && !Character.isWhitespace(before.charAt(0)) && "([{«“\n".indexOf(before.charAt(0)) < 0
                            && ".,،;:!?؟)]}»”·…\n".indexOf(text.charAt(0)) < 0 ? " " : "";
                    inserted = editor.commitText(prefix + text, 1);
                    } catch (RuntimeException ignored) { /* Keep the final text available for explicit Copy. */ }
                    if (!inserted) preview.setText(text);
                    render(panelString(inserted ? R.string.voice_inserted : R.string.voice_insert_failed));
                    if (inserted) switchIfRequested(request);
                }
                public void onPartialResults(Bundle partial) {
                    if (!current(request)) return;
                    if (partial == null) return;
                    ArrayList<String> values = partial.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (values != null && !values.isEmpty()) preview.setText(punctuate(values.get(0)));
                }
                public void onEvent(int type, Bundle params) { }
        };
    }

    private void listen(Binding request, String tag, boolean auto) {
        try {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this, new ComponentName(this, TinyAsrRecognitionService.class));
            recognizer.setRecognitionListener(listener(request));
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE, tag)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);
            if (auto) {
                intent.putExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_SWITCH, RecognizerIntent.LANGUAGE_SWITCH_BALANCED);
                intent.putStringArrayListExtra(RecognizerIntent.EXTRA_LANGUAGE_SWITCH_ALLOWED_LANGUAGES,
                        new ArrayList<>(Arrays.asList("en", "el")));
            }
            recognizer.startListening(intent);
        } catch (RuntimeException error) { recognitionError(SpeechRecognizer.ERROR_CLIENT); }
    }

    private void recognitionError(int error) {
        Binding request = active;
        abort();
        // Our provider reports missing packs as ERROR_CLIENT before API 31.
        needsSetup = error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE || error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS
                || error == SpeechRecognizer.ERROR_CLIENT;
        render(panelString(error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ? R.string.voice_models
                : error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ? R.string.voice_permission
                : error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ? R.string.voice_no_speech
                : R.string.voice_error, error));
        if (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) switchIfRequested(request);
    }

    private void switchIfRequested(Binding request) {
        if (request != null && request.switchKeyboard && isInputViewShown() && !sensitive
                && request.connection == getCurrentInputConnection() && request.epoch == editorEpoch) switchKeyboard();
    }

    private boolean pendingText() { return active == null && preview != null && preview.length() > 0; }

    void copyPreview() {
        if (!pendingText() || sensitive || !isInputViewShown()) return;
        try {
            android.content.ClipData clip = android.content.ClipData.newPlainText("dictation", preview.getText());
            android.os.PersistableBundle extras = new android.os.PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            if (Build.VERSION.SDK_INT >= 24) clip.getDescription().setExtras(extras);
            ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(clip);
            preview.setText("");
            render(panelString(R.string.copied));
        } catch (RuntimeException error) { render(panelString(R.string.voice_copy_failed)); }
    }

    private void openSetup() {
        if (active != null) return;
        if (pendingText()) { render(panelString(R.string.voice_pending_text)); return; }
        startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    void requestKeyboard() {
        if (active == null) {
            if (pendingText()) render(panelString(R.string.voice_pending_text));
            else switchKeyboard();
            return;
        }
        active.switchKeyboard = true;
        if (listening) finishListening();
        else render(panelString(R.string.voice_switch_finishing));
    }

    private void finishListening() {
        listening = false;
        try {
            recognizer.stopListening();
            render(panelString(active != null && active.switchKeyboard ? R.string.voice_switch_finishing : R.string.voice_finishing));
        } catch (RuntimeException error) { recognitionError(SpeechRecognizer.ERROR_CLIENT); }
    }

    /** Deferred switching waits for successful insertion or a no-speech outcome; overridden by the harness. */
    void switchKeyboard() {
        boolean switched = false;
        if (Build.VERSION.SDK_INT >= 28) switched = switchToPreviousInputMethod();
        else {
            android.os.IBinder token = getWindow().getWindow().getAttributes().token;
            if (token != null) switched = ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).switchToLastInputMethod(token);
        }
        if (!switched) ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();
    }

    static boolean hasEditorAction(EditorInfo info) {
        if (info == null || (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) return false;
        if (info.actionLabel != null && info.actionLabel.length() > 0) return true;
        int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
        return action >= EditorInfo.IME_ACTION_GO && action <= EditorInfo.IME_ACTION_PREVIOUS;
    }

    private InputConnection editingConnection() {
        EditorInfo info = getCurrentInputEditorInfo();
        return active == null && !pendingText() && isInputViewShown() && info != null && (info.inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_NULL
                ? getCurrentInputConnection() : null;
    }

    void edit(int key) {
        InputConnection editor = editingConnection();
        if (editor == null) return;
        try {
            boolean accepted;
            if (key == R.id.imeBackspace) {
                // Let the editor handle selection/Unicode deletion without reading its text (including passwords).
                sendDownUpKeyEvents(android.view.KeyEvent.KEYCODE_DEL); return;
            } else if (key == R.id.imeSpace) accepted = editor.commitText(" ", 1);
            else if (key == R.id.imeEnter) {
                EditorInfo info = getCurrentInputEditorInfo();
                accepted = hasEditorAction(info) ? editor.performEditorAction(
                        info.actionLabel != null && info.actionLabel.length() > 0 ? info.actionId : info.imeOptions & EditorInfo.IME_MASK_ACTION)
                        : editor.commitText("\n", 1);
            } else return;
            if (!accepted) render(panelString(R.string.voice_edit_failed));
        } catch (RuntimeException error) { render(panelString(R.string.voice_edit_failed)); }
    }

    private void abort() {
        if (active != null) active.valid = false;
        active = null; listening = false; needsSetup = false;
        if (recognizer != null) {
            SpeechRecognizer old = recognizer; recognizer = null;
            old.cancel(); old.destroy();
        }
        if (preview != null) preview.setText("");
    }

    private void render(String message) {
        if (status == null) return;
        if (!android.text.TextUtils.equals(status.getText(), message)) status.setText(message);
        start.setText(panelString(active == null ? R.string.voice_start : R.string.voice_stop));
        start.setContentDescription(panelString(active == null ? R.string.voice_start_description : R.string.voice_stop_description));
        start.setEnabled(!sensitive && (active == null || listening));
        boolean recoverable = !sensitive && pendingText();
        cancel.setEnabled(active != null || recoverable);
        language.setEnabled(active == null);
        copy.setVisibility(recoverable ? View.VISIBLE : View.GONE);
        copy.setEnabled(recoverable);
        more.setEnabled(active == null);
        setup.setVisibility(needsSetup ? View.VISIBLE : View.GONE);
        boolean editable = editingConnection() != null;
        backspace.setEnabled(editable); space.setEnabled(editable); enter.setEnabled(editable);
        EditorInfo info = getCurrentInputEditorInfo();
        boolean action = hasEditorAction(info);
        CharSequence label = action ? actionText(info) : panelString(R.string.voice_enter);
        enter.setText(label);
        enter.setContentDescription(action ? label : panelString(R.string.voice_enter_description));
    }
}
