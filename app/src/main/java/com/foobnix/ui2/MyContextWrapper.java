package com.foobnix.ui2;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

import com.foobnix.android.utils.LOG;
import com.foobnix.model.AppProfile;
import com.foobnix.model.AppState;
import com.foobnix.pdf.info.AppsConfig;
import com.foobnix.pdf.info.Urls;
import com.foobnix.pdf.info.model.BookCSS;
import com.foobnix.pdf.info.widget.DialogTranslateFromTo;

import org.ebookdroid.droids.mupdf.codec.MuPdfDocument;

import java.util.Locale;

public class MyContextWrapper {


    @TargetApi(24)
    public static ContextWrapper wrap(Context context) {

        AppProfile.init(context);
        com.foobnix.model.RebrandMigration.enforcePalette(context);

        // The language is resolved before the activity is created, so the one-time reset
        // that RebrandMigration performs runs too late for the first window. Until that
        // flag is written, follow the system language here as well.
        boolean firstRunOfThisBuild = !context.getApplicationContext()
                                              .getSharedPreferences("omnishelf_migrate", Context.MODE_PRIVATE)
                                              .getBoolean("ui_defaults_v2", false);
        if (firstRunOfThisBuild) {
            AppState.get().appLang = AppState.MY_SYSTEM_LANG;
        }

        if (AppState.MY_SYSTEM_LANG.equals(AppState.get().appLang) && BookCSS.get().appFontScale == 1.0f) {
            LOG.d("ContextWrapper skip");
            return new ContextWrapper(context);
        }

        String language = AppState.get().appLang;
        final float scale = BookCSS.get().appFontScale;

        Resources res = context.getResources();
        Configuration configuration = res.getConfiguration();
        configuration.fontScale = scale;

        if (AppState.MY_SYSTEM_LANG.equals(AppState.get().appLang)) {
            language = Urls.getLangCode();
        }

        LOG.d("ContextWrapper language", language);

        Locale newLocale = resolveLocale(language);

        LOG.d("ContextWrapper newLocale", newLocale.getDisplayName(), newLocale.getCountry());

        if (Build.VERSION.SDK_INT >= 24) {
            configuration.setLocale(newLocale);
            LocaleList localeList = new LocaleList(newLocale);
            LocaleList.setDefault(localeList);
            configuration.setLocales(localeList);

            context = context.createConfigurationContext(configuration);

        } else if (Build.VERSION.SDK_INT >= 17) {
            configuration.setLocale(newLocale);
            context = context.createConfigurationContext(configuration);
        } else {
            configuration.locale = newLocale;
            res.updateConfiguration(configuration, res.getDisplayMetrics());
        }

        return new ContextWrapper(context);
    }

    /** Resolves Android res-qualifier codes (e.g. zh-rCN, pt-rBR, b+es+419, fil) to a proper Locale. */
    public static Locale resolveLocale(String language) {
        if (language == null || language.isEmpty()) {
            return Locale.getDefault();
        }
        if ("zh".equals(language)) {
            return Locale.getDefault();
        }
        if (DialogTranslateFromTo.CHINESE_SIMPLE.equals(language)) {
            return Locale.SIMPLIFIED_CHINESE;
        }
        if (DialogTranslateFromTo.CHINESE_TRADITIOANAL.equals(language)) {
            return Locale.TRADITIONAL_CHINESE;
        }
        if ("b+es+419".equals(language)) {
            return Locale.forLanguageTag("es-419");
        }
        int rIdx = language.indexOf("-r");
        if (rIdx > 0 && rIdx + 2 < language.length()) {
            return new Locale(language.substring(0, rIdx), language.substring(rIdx + 2));
        }
        return Locale.forLanguageTag(language);
    }

    @SuppressWarnings("deprecation")
    public static Locale getSystemLocaleLegacy(Configuration config) {
        return config.locale;
    }

    @TargetApi(Build.VERSION_CODES.N)
    public static Locale getSystemLocale(Configuration config) {
        return config.getLocales().get(0);
    }

    @SuppressWarnings("deprecation")
    public static void setSystemLocaleLegacy(Configuration config, Locale locale) {
        config.locale = locale;
    }

    @TargetApi(Build.VERSION_CODES.N)
    public static void setSystemLocale(Configuration config, Locale locale) {
        config.setLocale(locale);
    }
}