package dev.tinyasr.app;

import android.content.Context;

final class ResultLabel {
    static final String LIVE = "rhetor:live";
    static final String CAPTIONS = "rhetor:captions";

    static String render(Context screen, String saved) {
        if (saved == null) return "";
        switch (saved) {
            case LIVE:
            case "Ζωντανή μεταγραφή":
            case "Live transcription":
            case "live session":
                return screen.getString(R.string.meta_live);
            case CAPTIONS:
            case "Ζωντανοί υπότιτλοι κατά την εγγραφή. Για πλήρη μεταγραφή επίλεξε Αποθηκευμένες ηχογραφήσεις → Μεταγραφή.":
            case "live captions while recording · Saved recordings → Transcribe for the full pass":
                return screen.getString(R.string.meta_captions);
            default:
                return saved;
        }
    }

    private ResultLabel() {}
}
