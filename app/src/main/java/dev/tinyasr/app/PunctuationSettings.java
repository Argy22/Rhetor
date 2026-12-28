// SPDX-License-Identifier: GPL-3.0-or-later
package dev.tinyasr.app;

import android.content.Context;

final class PunctuationSettings {
    private static final String KEY = "ime_spoken_punctuation";

    static int mode(Context context) {
        int value = context.getSharedPreferences("tinyasr", Context.MODE_PRIVATE)
            .getInt(KEY, SpokenPunctuation.DIRECT);
        return value >= 0 && value <= 2 ? value : SpokenPunctuation.OFF;
    }

    static void save(Context context, int mode) {
        context.getSharedPreferences("tinyasr", Context.MODE_PRIVATE).edit().putInt(KEY, mode).apply();
    }

    static void choose(MainActivity screen) {
        Sheet.choose(screen, R.string.spoken_punctuation,
                screen.getResources().getTextArray(R.array.spoken_options), mode(screen),
                index -> save(screen, index));
    }
}
