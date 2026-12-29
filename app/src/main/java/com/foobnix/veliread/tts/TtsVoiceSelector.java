package com.foobnix.veliread.tts;

import android.os.Build;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Automatic language detection and best offline high-quality voice selector.
 * Prioritizes local offline voices (!isNetworkConnectionRequired) with QUALITY_VERY_HIGH / QUALITY_HIGH.
 */
public final class TtsVoiceSelector {

    private TtsVoiceSelector() {
    }

    /**
     * Detects dominant script/language from a sample of book text.
     */
    public static Locale detectLocale(String sample, Locale fallback) {
        if (sample == null || sample.trim().isEmpty()) {
            return fallback != null ? fallback : Locale.getDefault();
        }
        int cjk = 0, kana = 0, hangul = 0, cyrillic = 0, arabic = 0, devanagari = 0, thai = 0, latin = 0;
        int limit = Math.min(sample.length(), 600);
        for (int i = 0; i < limit; i++) {
            char ch = sample.charAt(i);
            Character.UnicodeBlock b = Character.UnicodeBlock.of(ch);
            if (b == Character.UnicodeBlock.HIRAGANA || b == Character.UnicodeBlock.KATAKANA) {
                kana++;
            } else if (b == Character.UnicodeBlock.HANGUL_SYLLABLES || b == Character.UnicodeBlock.HANGUL_JAMO) {
                hangul++;
            } else if (b == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                    || b == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS) {
                cjk++;
            } else if (b == Character.UnicodeBlock.CYRILLIC) {
                cyrillic++;
            } else if (b == Character.UnicodeBlock.ARABIC) {
                arabic++;
            } else if (b == Character.UnicodeBlock.DEVANAGARI) {
                devanagari++;
            } else if (b == Character.UnicodeBlock.THAI) {
                thai++;
            } else if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')) {
                latin++;
            }
        }
        if (kana >= 3) return Locale.JAPAN;
        if (hangul >= 3) return Locale.KOREA;
        if (cjk >= 4) return Locale.SIMPLIFIED_CHINESE;
        if (arabic >= 4) return new Locale("ar");
        if (cyrillic >= 4) return new Locale("ru", "RU");
        if (devanagari >= 4) return new Locale("hi", "IN");
        if (thai >= 4) return new Locale("th", "TH");
        if (latin >= 6) {
            if (fallback != null && isLatinFallback(fallback.getLanguage())) {
                return fallback;
            }
            return Locale.US;
        }
        return fallback != null ? fallback : Locale.getDefault();
    }

    private static boolean isLatinFallback(String lang) {
        if (lang == null) return false;
        return lang.equals("en") || lang.equals("es") || lang.equals("fr") || lang.equals("de")
                || lang.equals("pt") || lang.equals("it") || lang.equals("nl") || lang.equals("pl")
                || lang.equals("tr") || lang.equals("vi") || lang.equals("id");
    }

    /**
     * Lists offline-ready voices matching the given language, sorted highest quality first.
     */
    public static List<Voice> listOfflineVoices(TextToSpeech tts, Locale target) {
        List<Voice> out = new ArrayList<>();
        if (tts == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            return out;
        }
        try {
            Set<Voice> voices = tts.getVoices();
            if (voices == null) return out;
            String wantLang = target != null ? target.getLanguage() : "";
            for (Voice v : voices) {
                if (v == null || v.isNetworkConnectionRequired()) continue;
                Locale vl = v.getLocale();
                if (wantLang.isEmpty() || (vl != null && wantLang.equalsIgnoreCase(vl.getLanguage()))) {
                    out.add(v);
                }
            }
            Collections.sort(out, new Comparator<Voice>() {
                @Override
                public int compare(Voice a, Voice b) {
                    return Integer.compare(b.getQuality(), a.getQuality());
                }
            });
        } catch (Throwable ignored) {
        }
        return out;
    }

    /**
     * Automatically sets the detected language and selects the highest-quality offline voice.
     */
    public static Voice autoSelectBestVoice(TextToSpeech tts, String sampleText, Locale fallback) {
        if (tts == null) return null;
        Locale detected = detectLocale(sampleText, fallback);
        try {
            tts.setLanguage(detected);
        } catch (Throwable ignored) {
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) return null;
        List<Voice> candidates = listOfflineVoices(tts, detected);
        if (!candidates.isEmpty()) {
            Voice best = candidates.get(0);
            try {
                tts.setVoice(best);
                return best;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static String qualityTag(Voice voice) {
        if (voice == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) return "Standard";
        int q = voice.getQuality();
        if (q >= Voice.QUALITY_VERY_HIGH) return "HD+ Offline";
        if (q >= Voice.QUALITY_HIGH) return "HD Offline";
        return "Offline";
    }
}
