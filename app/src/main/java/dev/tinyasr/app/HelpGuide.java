// SPDX-License-Identifier: GPL-3.0-or-later
package dev.tinyasr.app;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.view.ViewCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

/** Native, scrollable guide. Only explicit taps on credits open an external app. */
final class HelpGuide {
    private final MainActivity screen;
    private final LinearLayout body;
    private final ScrollView scroll;
    private final ArrayList<TextView> sections = new ArrayList<>();
    private final int ink, accent, panel, panelText, mutedPanel, mutedInk, outline;

    HelpGuide(MainActivity activity) {
        screen = activity;
        scroll = new ScrollView(screen);
        body = new LinearLayout(screen);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(22), dp(4), dp(22), dp(22));
        scroll.addView(body);
        ink = color(com.google.android.material.R.attr.colorOnSurface);
        accent = color(androidx.appcompat.R.attr.colorPrimary);
        panel = color(com.google.android.material.R.attr.colorPrimaryContainer);
        panelText = color(com.google.android.material.R.attr.colorOnPrimaryContainer);
        mutedPanel = color(com.google.android.material.R.attr.colorSurfaceContainerHigh);
        mutedInk = color(com.google.android.material.R.attr.colorOnSurfaceVariant);
        outline = color(com.google.android.material.R.attr.colorOutline);
    }

    private int color(int attr) {
        return MaterialColors.getColor(body, attr);
    }

    private int dp(int value) {
        return Math.round(value * screen.getResources().getDisplayMetrics().density);
    }

    void show() {
        build();
        AlertDialog dialog = new MaterialAlertDialogBuilder(screen)
                .setTitle(R.string.guide_title)
                .setView(scroll)
                .setNeutralButton(R.string.guide_contents, null)
                .setPositiveButton(R.string.close, null).show();
        dialog.getButton(android.content.DialogInterface.BUTTON_NEUTRAL)
                .setOnClickListener(v -> contents());
    }

    private void contents() {
        CharSequence[] titles = new CharSequence[sections.size()+1];
        titles[0] = screen.getText(R.string.guide_title);
        for (int i=0; i<sections.size(); i++) titles[i+1] = sections.get(i).getText();
        Sheet.show(screen, screen.getText(R.string.guide_contents), titles, index -> {
            View heading = index == 0 ? body.getChildAt(0) : sections.get(index-1);
            scroll.post(() -> {
                if (!scroll.isAttachedToWindow()) return;
                scroll.scrollTo(0, index == 0 ? 0 : Math.max(0, heading.getTop()-dp(8)));
                heading.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_FOCUSED);
            });
        });
    }

    private void add(View child, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(gap);
        body.addView(child, params);
    }

    private TextView text(int id, int sp, int color, boolean bold) {
        TextView view = new TextView(screen);
        view.setText(screen.getText(id));
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setLineSpacing(0, 1.14f);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private void section(int id) {
        View divider = new View(screen);
        divider.setBackgroundColor(outline);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(1));
        params.topMargin = dp(26);
        body.addView(divider, params);
        TextView heading = text(id, 21, accent, true);
        ViewCompat.setAccessibilityHeading(heading, true);
        sections.add(heading);
        add(heading, 18);
    }

    private void sub(int id) {
        TextView heading = text(id, 17, ink, true);
        ViewCompat.setAccessibilityHeading(heading, true);
        add(heading, 18);
    }

    private void p(int id) { add(text(id, 16, ink, false), 10); }

    private void bullet(int id) {
        TextView line = text(id, 16, ink, false);
        line.setText(TextUtils.concat("•  ", line.getText()));
        add(line, 7);
    }

    private void box(int id, boolean note) {
        TextView view = text(id, 16, note ? panelText : ink, false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(note ? panel : mutedPanel);
        bg.setCornerRadius(dp(14));
        view.setBackground(bg);
        view.setPadding(dp(14), dp(12), dp(14), dp(12));
        add(view, 12);
    }

    private void row(int label, int symbol, boolean header, boolean shaded) {
        LinearLayout line = new LinearLayout(screen);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(dp(9), dp(7), dp(9), dp(7));
        if (header || shaded) line.setBackgroundColor(header ? panel : mutedPanel);
        TextView left = text(label, header ? 14 : 15, header ? panelText : ink, header);
        TextView right = text(symbol, header ? 14 : 21, header ? panelText : accent, true);
        right.setGravity(Gravity.CENTER);
        line.addView(left, new LinearLayout.LayoutParams(0, -2, 2f));
        line.addView(right, new LinearLayout.LayoutParams(0, -2, 1f));
        add(line, header ? 12 : 0);
    }

    private void link(int id, String address) {
        MaterialButton button = new MaterialButton(screen, null, androidx.appcompat.R.attr.borderlessButtonStyle);
        button.setText(id);
        button.setSingleLine(false);
        button.setAllCaps(false);
        button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        button.setIconResource(R.drawable.ic_r_external);
        button.setMinHeight(dp(48));
        button.setOnClickListener(v -> {
            try {
                screen.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(address)));
            } catch (ActivityNotFoundException | SecurityException unavailable) {
                Toast.makeText(screen, R.string.no_browser, Toast.LENGTH_LONG).show();
            }
        });
        add(button, 2);
    }

    private void build() {
        p(R.string.guide_intro_p_2);
        p(R.string.guide_intro_p_3);
        section(R.string.guide_keyboard);
        p(R.string.guide_keyboard_p_1);
        sub(R.string.guide_keyboard_sub_2);
        p(R.string.guide_keyboard_p_3);
        p(R.string.guide_keyboard_p_4);
        sub(R.string.guide_keyboard_sub_5);
        p(R.string.guide_keyboard_p_6);
        sub(R.string.guide_keyboard_sub_7);
        p(R.string.guide_keyboard_p_8);
        bullet(R.string.guide_keyboard_bullet_9);
        bullet(R.string.guide_keyboard_bullet_10);
        bullet(R.string.guide_keyboard_bullet_11);
        box(R.string.guide_keyboard_note_12, true);
        section(R.string.guide_auto);
        p(R.string.guide_auto_p_1);
        p(R.string.guide_auto_p_2);
        p(R.string.guide_auto_p_3);
        section(R.string.guide_punctuation);
        p(R.string.guide_punctuation_p_1);
        p(R.string.guide_punctuation_p_2);
        p(R.string.guide_punctuation_p_3);
        sub(R.string.guide_punctuation_sub_4);
        p(R.string.guide_punctuation_p_5);
        box(R.string.guide_punctuation_example_6, false);
        p(R.string.guide_punctuation_p_7);
        sub(R.string.guide_punctuation_sub_8);
        p(R.string.guide_punctuation_p_9);
        box(R.string.guide_punctuation_example_10, false);
        sub(R.string.guide_punctuation_sub_11);
        p(R.string.guide_punctuation_p_12);
        p(R.string.guide_punctuation_p_13);
        box(R.string.guide_punctuation_example_14, false);
        sub(R.string.guide_punctuation_sub_15);
        row(R.string.guide_punctuation_head_16, R.string.guide_punctuation_head_16_symbol, true, false);
        row(R.string.guide_punctuation_row_17, R.string.guide_punctuation_row_17_symbol, false, true);
        row(R.string.guide_punctuation_row_18, R.string.guide_punctuation_row_18_symbol, false, false);
        row(R.string.guide_punctuation_row_19, R.string.guide_punctuation_row_19_symbol, false, true);
        row(R.string.guide_punctuation_row_20, R.string.guide_punctuation_row_20_symbol, false, false);
        row(R.string.guide_punctuation_row_21, R.string.guide_punctuation_row_21_symbol, false, true);
        row(R.string.guide_punctuation_row_22, R.string.guide_punctuation_row_22_symbol, false, false);
        row(R.string.guide_punctuation_row_23, R.string.guide_punctuation_row_23_symbol, false, true);
        row(R.string.guide_punctuation_row_24, R.string.guide_punctuation_row_24_symbol, false, false);
        row(R.string.guide_punctuation_row_25, R.string.guide_punctuation_row_25_symbol, false, true);
        row(R.string.guide_punctuation_row_26, R.string.guide_punctuation_row_26_symbol, false, false);
        row(R.string.guide_punctuation_row_27, R.string.guide_punctuation_row_27_symbol, false, true);
        row(R.string.guide_punctuation_row_28, R.string.guide_punctuation_row_28_symbol, false, false);
        sub(R.string.guide_punctuation_sub_29);
        p(R.string.guide_punctuation_p_30);
        bullet(R.string.guide_punctuation_bullet_31);
        bullet(R.string.guide_punctuation_bullet_32);
        section(R.string.guide_numbers);
        p(R.string.guide_numbers_p_1);
        p(R.string.guide_numbers_p_2);
        sub(R.string.guide_numbers_sub_3);
        p(R.string.guide_numbers_p_4);
        sub(R.string.guide_numbers_sub_5);
        p(R.string.guide_numbers_p_6);
        box(R.string.guide_numbers_example_7, false);
        sub(R.string.guide_numbers_sub_8);
        p(R.string.guide_numbers_p_9);
        box(R.string.guide_numbers_example_10, false);
        sub(R.string.guide_numbers_sub_11);
        bullet(R.string.guide_numbers_bullet_12);
        bullet(R.string.guide_numbers_bullet_13);
        bullet(R.string.guide_numbers_bullet_14);
        bullet(R.string.guide_numbers_bullet_15);
        section(R.string.guide_transcript);
        sub(R.string.guide_transcript_sub_1);
        p(R.string.guide_transcript_p_2);
        p(R.string.guide_transcript_p_3);
        p(R.string.guide_transcript_p_4);
        sub(R.string.guide_transcript_sub_5);
        p(R.string.guide_transcript_p_6);
        p(R.string.guide_transcript_p_7);
        sub(R.string.guide_transcript_sub_8);
        p(R.string.guide_transcript_p_9);
        bullet(R.string.guide_transcript_bullet_10);
        bullet(R.string.guide_transcript_bullet_11);
        bullet(R.string.guide_transcript_bullet_12);
        section(R.string.guide_recordings);
        p(R.string.guide_recordings_p_1);
        sub(R.string.guide_recordings_sub_2);
        p(R.string.guide_recordings_p_3);
        p(R.string.guide_recordings_p_4);
        p(R.string.guide_recordings_p_5);
        sub(R.string.guide_recordings_sub_6);
        p(R.string.guide_recordings_p_7);
        p(R.string.guide_recordings_p_8);
        box(R.string.guide_recordings_note_9, true);
        sub(R.string.guide_recordings_sub_10);
        p(R.string.guide_recordings_p_11);
        p(R.string.guide_recordings_p_12);
        section(R.string.guide_models);
        p(R.string.guide_models_p_1);
        p(R.string.guide_models_p_2);
        sub(R.string.guide_models_sub_3);
        p(R.string.guide_models_p_4);
        p(R.string.guide_models_p_5);
        p(R.string.guide_models_p_6);
        p(R.string.guide_models_p_7);
        p(R.string.guide_models_p_8);
        p(R.string.guide_models_p_9);
        sub(R.string.guide_models_sub_10);
        p(R.string.guide_models_p_11);
        p(R.string.guide_models_p_12);
        p(R.string.guide_models_p_13);
        sub(R.string.guide_models_sub_14);
        p(R.string.guide_models_p_15);
        p(R.string.guide_models_p_16);
        box(R.string.guide_models_note_17, true);
        section(R.string.guide_language);
        p(R.string.guide_language_p_1);
        bullet(R.string.guide_language_bullet_2);
        bullet(R.string.guide_language_bullet_3);
        p(R.string.guide_language_p_4);
        p(R.string.guide_language_p_5);
        section(R.string.guide_system);
        p(R.string.guide_system_p_1);
        p(R.string.guide_system_p_2);
        p(R.string.guide_system_p_3);
        box(R.string.guide_system_example_4, false);
        p(R.string.guide_system_p_5);
        section(R.string.guide_privacy);
        p(R.string.guide_privacy_p_1);
        bullet(R.string.guide_privacy_bullet_2);
        bullet(R.string.guide_privacy_bullet_3);
        bullet(R.string.guide_privacy_bullet_4);
        bullet(R.string.guide_privacy_bullet_5);
        bullet(R.string.guide_privacy_bullet_6);
        p(R.string.guide_privacy_p_7);
        p(R.string.guide_privacy_p_8);
        section(R.string.guide_troubleshooting);
        sub(R.string.guide_troubleshooting_sub_1);
        p(R.string.guide_troubleshooting_p_2);
        sub(R.string.guide_troubleshooting_sub_3);
        p(R.string.guide_troubleshooting_p_4);
        sub(R.string.guide_troubleshooting_sub_5);
        p(R.string.guide_troubleshooting_p_6);
        sub(R.string.guide_troubleshooting_sub_7);
        p(R.string.guide_troubleshooting_p_8);
        p(R.string.guide_troubleshooting_p_9);
        p(R.string.guide_troubleshooting_p_10);
        section(R.string.guide_credits);
        p(R.string.guide_credits_p_1);
        sub(R.string.guide_credits_sub_2);
        link(R.string.guide_credits_link_3, "https://github.com/Argy22");
        sub(R.string.guide_credits_sub_4);
        link(R.string.guide_credits_link_5, "https://github.com/yshalsager/mumli");
        sub(R.string.guide_credits_sub_6);
        link(R.string.guide_credits_link_7, "https://github.com/dkaraush/tinyasr");
        sub(R.string.guide_credits_sub_8);
        bullet(R.string.guide_credits_bullet_9);
        bullet(R.string.guide_credits_bullet_10);
        bullet(R.string.guide_credits_bullet_11);
        sub(R.string.guide_credits_sub_12);
        link(R.string.guide_credits_link_13, "https://github.com/Argy22/Rhetor");
    }
}
