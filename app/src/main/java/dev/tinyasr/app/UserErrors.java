// SPDX-License-Identifier: GPL-3.0-or-later
package dev.tinyasr.app;

import android.content.Context;

/** Keep detailed diagnostic strings intact in logs. Translate at the UI boundary. */
final class UserErrors {
    static String localize(Context context, String value) {
        if (value == null || !"el".equals(context.getString(R.string.interface_code))) return value;
        if (value.startsWith("could not decode ")) return "Αδυναμία αποκωδικοποίησης του αρχείου " + value.substring(17);
        if (value.startsWith("cannot read ") || value.startsWith("cannot open ")) return "Δεν ήταν δυνατό το άνοιγμα του αρχείου.";
        if (value.startsWith("unsupported file ")) return "Επίλεξε μοντέλο .tzf ή το αρχείο silero_vad.onnx.";
        if (value.startsWith("could not store ")) return "Δεν ήταν δυνατή η αποθήκευση του αρχείου.";
        if (value.startsWith("microphone read failed")) return "Αποτυχία λήψης ήχου από το μικρόφωνο.";
        if (value.endsWith("existing model was kept")) return "Μη έγκυρο ή ελλιπές μοντέλο. Διατηρήθηκε το προηγούμενο.";
        switch (value) {
            case "no model loaded": return "Δεν έχει φορτωθεί μοντέλο.";
            case "invalid model language": case "invalid language count":
            case "unknown legacy language set": case "invalid legacy language": return "Άγνωστη γλώσσα μοντέλου.";
            case "unsupported TZF generation": return "Η έκδοση του μοντέλου TZF δεν υποστηρίζεται.";
            case "not a TZF model": case "invalid TZF setting count": case "truncated TZF header":
            case "truncated or oversized TZF header": case "invalid TZF string": return "Το μοντέλο TZF δεν είναι έγκυρο.";
            case "model changed while reading metadata": return "Το μοντέλο άλλαξε. Δοκίμασε ξανά.";
            case "selected language is no longer in this model; select it again": return "Η γλώσσα δεν υπάρχει πλέον στο μοντέλο. Επίλεξε άλλη γλώσσα.";
            case "Language detection is built in; no tinylid model import is needed.": return "Η ανίχνευση γλώσσας είναι ενσωματωμένη. Δεν χρειάζεται εισαγωγή του tinylid.";
            case "import cancelled": return "Η εισαγωγή ακυρώθηκε.";
            case "file exceeds 256 MiB": return "Το αρχείο υπερβαίνει τα 256 MiB.";
            case "microphone is still active": return "Το μικρόφωνο χρησιμοποιείται ακόμη.";
            case "microphone unavailable": return "Το μικρόφωνο δεν είναι διαθέσιμο.";
            case "microphone did not start": return "Το μικρόφωνο δεν ενεργοποιήθηκε.";
            case "microphone did not stop": return "Το μικρόφωνο δεν απενεργοποιήθηκε.";
            case "microphone silenced by Android or another app": return "Το Android ή άλλη εφαρμογή έθεσε το μικρόφωνο σε σίγαση.";
            case "cannot create recording directory": return "Αδυναμία δημιουργίας φακέλου ηχογραφήσεων.";
            case "audio is longer than 30 minutes — split it first": return "Χώρισε την ηχογράφηση σε τμήματα έως 30 λεπτών.";
            case "no audio track": case "WAV has no audio data": return "Δεν βρέθηκε ήχος στο αρχείο.";
            case "audio decoder stalled": return "Η αποκωδικοποίηση του ήχου σταμάτησε.";
            case "not a WAVE file": case "truncated WAV chunk": case "short WAV format":
            case "partial WAV frame": case "WAV data precedes format": return "Το αρχείο WAV είναι ελλιπές ή μη έγκυρο.";
            case "audio format changed mid-stream": case "unsupported PCM format": case "partial PCM frame":
            case "non-finite audio sample": return "Η μορφή ήχου δεν υποστηρίζεται.";
            case "export failed": case "cannot open export destination": return context.getString(R.string.export_failed);
            case "could not save transcript; audio was kept": return "Η αποθήκευση της μεταγραφής απέτυχε. Ο ήχος διατηρήθηκε.";
            case "transcription cancelled": return "Η μεταγραφή ακυρώθηκε.";
            default: return value;
        }
    }
}
