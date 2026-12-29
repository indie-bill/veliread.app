package com.foobnix.veliread.tts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Curated catalog of verified HTTP-200 open-source broadcast-grade neural TTS voice packs.
 * All legacy 8 kHz models (aishell3) have been permanently removed.
 * Every model in this catalog runs at >= 22,050 Hz (24 kHz Kokoro / 44.1 kHz MeloTTS / 22.05 kHz Piper).
 *
 * Mirror order (verified HTTP 200 via live curl probe on 2026-12-27):
 * 1. hk.gh-proxy.org  (200, 1.12s, ~856 KB/s)
 * 2. github.com       (200, 1.34s, ~649 KB/s)
 * 3. hk.gh-proxy.com  (200, 1.60s, ~611 KB/s)
 * 4. gh-proxy.com     (200, 1.02s, ~492 KB/s)
 */
public final class NeuralTtsCatalog {
    private static final String BASE_URL =
            "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/";
    private static final String MIRROR_HK_ORG =
            "https://hk.gh-proxy.org/" + BASE_URL;
    private static final String MIRROR_HK_COM =
            "https://hk.gh-proxy.com/" + BASE_URL;
    private static final String MIRROR_GH_PROXY =
            "https://gh-proxy.com/" + BASE_URL;

    private static final List<VoicePack> CATALOG;

    private static VoicePack pack(String id, String name, String lang, String engine, String lic,
                                  long bytes, int sr, String archive) {
        return new VoicePack(
                id, name, lang, engine, lic, bytes, sr,
                MIRROR_HK_ORG + archive,
                Arrays.asList(
                        BASE_URL + archive,
                        MIRROR_HK_COM + archive,
                        MIRROR_GH_PROXY + archive
                ),
                "");
    }

    static {
        List<VoicePack> list = new ArrayList<>();
        // #1 Recommended: Kokoro v1.1 INT8 multilingual (24 kHz, Apache-2.0, single self-contained archive)
        list.add(pack(
                "kokoro-int8-multi-lang-v1_1",
                "播音级多语女声 · Kokoro 24kHz 高清",
                "zh-CN", "Kokoro/ONNX", "Apache-2.0",
                147082503L, 24000,
                "kokoro-int8-multi-lang-v1_1.tar.bz2"));
        // #2 Lightweight fast Chinese voice: Piper Xiao Ya (22.05 kHz, 58 MB, fast CPU RTF << 0.5)
        // Replaces heavy unquantized 167 MB vits-melo-tts-zh_en (44.1 kHz, slow load & RTF > 1 on phone CPU).
        list.add(pack(
                "vits-piper-zh_CN-xiao_ya-medium",
                "轻快中文女声 · Piper 22kHz 极速",
                "zh-CN", "Piper/VITS", "MIT",
                60462944L, 22050,
                "vits-piper-zh_CN-xiao_ya-medium.tar.bz2"));
        // #3 English (US) Piper 22.05 kHz
        list.add(pack(
                "vits-piper-en_US-lessac-medium",
                "English (US) · Lessac Neural",
                "en-US", "Piper/VITS", "MIT / Public Domain",
                67230653L, 22050,
                "vits-piper-en_US-lessac-medium.tar.bz2"));
        // #4 Spanish (ES) Piper 22.05 kHz
        list.add(pack(
                "vits-piper-es_ES-sharvard-medium",
                "Español (ES) · Sharvard Neural",
                "es-ES", "Piper/VITS", "CC-BY-4.0",
                80318184L, 22050,
                "vits-piper-es_ES-sharvard-medium.tar.bz2"));
        // #5 German (DE) Piper 22.05 kHz
        list.add(pack(
                "vits-piper-de_DE-thorsten-medium",
                "Deutsch (DE) · Thorsten Neural",
                "de-DE", "Piper/VITS", "CC0-1.0",
                67214254L, 22050,
                "vits-piper-de_DE-thorsten-medium.tar.bz2"));
        // #6 French (FR) Piper 22.05 kHz
        list.add(pack(
                "vits-piper-fr_FR-siwis-medium",
                "Français (FR) · Siwis Neural",
                "fr-FR", "Piper/VITS", "CC-BY-4.0",
                67207459L, 22050,
                "vits-piper-fr_FR-siwis-medium.tar.bz2"));
        CATALOG = Collections.unmodifiableList(list);
    }

    private NeuralTtsCatalog() {
    }

    public static List<VoicePack> all() {
        return CATALOG;
    }

    public static VoicePack findById(String id) {
        if (id == null) return null;
        for (VoicePack p : CATALOG) {
            if (p.id.equals(id)) return p;
        }
        return null;
    }

    public static VoicePack recommendedForLocale(Locale locale) {
        if (locale == null) return CATALOG.get(0);
        String lang = locale.getLanguage().toLowerCase(Locale.US);
        for (VoicePack p : CATALOG) {
            if (p.languageTag.toLowerCase(Locale.US).startsWith(lang)) {
                return p;
            }
        }
        return CATALOG.get(0);
    }
}
