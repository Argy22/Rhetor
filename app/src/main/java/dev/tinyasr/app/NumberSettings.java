// SPDX-License-Identifier: GPL-3.0-or-later
package dev.tinyasr.app;

import android.content.Context;

final class NumberSettings {
    private static final String KEY = "dictation_number_style";

    static int mode(Context context) {
        int value = context.getSharedPreferences("tinyasr", Context.MODE_PRIVATE)
            .getInt(KEY, SpokenNumbers.ORIGINAL);
        return value >= 0 && value <= 2 ? value : SpokenNumbers.ORIGINAL;
    }

    static void save(Context context, int mode) {
        context.getSharedPreferences("tinyasr", Context.MODE_PRIVATE).edit().putInt(KEY, mode).apply();
    }

    static void choose(MainActivity screen) {
        Sheet.choose(screen, R.string.number_style,
                screen.getResources().getTextArray(R.array.number_options), mode(screen),
                index -> save(screen, index));
    }
}
