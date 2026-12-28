// SPDX-License-Identifier: GPL-3.0-or-later
package dev.tinyasr.app;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import java.util.Locale;

/** UI only. Never change the speech recognizer's requested language. */
final class InterfaceLanguage {
    private static final String KEY = "interface_locale";

    static Context localized(Context base) {
        if (Build.VERSION.SDK_INT >= 33) return base;
        String code = base.getSharedPreferences("tinyasr", Context.MODE_PRIVATE).getString(KEY, "");
        if (code.isEmpty()) return base;
        Configuration cfg = new Configuration(base.getResources().getConfiguration());
        cfg.setLocale(Locale.forLanguageTag(code));
        return base.createConfigurationContext(cfg);
    }

    /** The keyboard can have its own window configuration and outlive an Activity. */
    static String keyboardCode(Context service) {
        if (Build.VERSION.SDK_INT >= 33) {
            android.app.LocaleManager manager = service.getSystemService(android.app.LocaleManager.class);
            if (manager != null) {
                android.os.LocaleList locales = manager.getApplicationLocales();
                if (locales.isEmpty()) locales = manager.getSystemLocales();
                for (int i = 0; i < locales.size(); i++) {
                    String lang = locales.get(i).getLanguage();
                    if ("el".equals(lang) || "en".equals(lang)) return lang;
                }
                return "en";
            }
        }
        String choice = service.getSharedPreferences("tinyasr", Context.MODE_PRIVATE).getString(KEY, "");
        return choice.isEmpty() ? service.getApplicationContext().getString(R.string.interface_code) : choice;
    }

    static Context keyboardContext(Context service, String code) {
        Configuration override = new Configuration();
        override.setLocale(Locale.forLanguageTag(code));
        Context local = service.createConfigurationContext(override);
        return new android.view.ContextThemeWrapper(local, R.style.AppTheme);
    }

    static void choose(MainActivity screen) {
        boolean greek = "el".equals(screen.getString(R.string.interface_code));
        Sheet.choose(screen, R.string.interface_language, new String[]{"Ελληνικά", "English"},
                greek ? 0 : 1, index -> {
            String code = index == 0 ? "el" : "en";
            if (Build.VERSION.SDK_INT >= 33) {
                screen.getSystemService(android.app.LocaleManager.class)
                        .setApplicationLocales(android.os.LocaleList.forLanguageTags(code));
            } else {
                screen.getSharedPreferences("tinyasr", Context.MODE_PRIVATE).edit().putString(KEY, code).apply();
                screen.recreate();
            }
        });
    }
}
