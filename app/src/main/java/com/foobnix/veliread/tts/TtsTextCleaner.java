package com.foobnix.veliread.tts;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Computational-linguistics text cleaning pipeline for natural read-aloud TTS.
 * Removes PDF/EPUB running headers, footers, standalone page numbers, decorative dividers,
 * heals English hyphenated line-break splits ("word-\nnext" -> "wordnext"), and joins
 * mid-sentence hard line wraps while preserving real paragraph breaks and headings.
 */
public final class TtsTextCleaner {

    private static final Pattern DECORATIVE_LINE = Pattern.compile("^[\\s\\-=_*~·•—–#]{3,}$");
    private static final Pattern BARE_PAGE_NUM = Pattern.compile("^\\s*[-—–\\[\\(]?\\s*\\d{1,5}\\s*[-—–\\]\\)]?\\s*$");
    private static final Pattern PAGE_OF_PATTERN = Pattern.compile("^\\s*(page|p\\.|pg\\.)\\s*\\d+(\\s*(of|/)\\s*\\d+)?\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern ZH_PAGE_NUM = Pattern.compile("^\\s*第\\s*\\d{1,5}\\s*页(\\s*/\\s*共?\\s*\\d+\\s*页)?\\s*$");
    private static final Pattern RATIO_PAGE_NUM = Pattern.compile("^\\s*\\d{1,5}\\s*/\\s*\\d{1,5}\\s*$");
    private static final Pattern HYPHEN_BREAK = Pattern.compile("([A-Za-z]{2,})-\\s*\\n\\s*([a-z]{2,})");
    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+");
    private static final Pattern TERMINAL_PUNCT = Pattern.compile("[。！？；.!?;:\"”’」』\\)]\\s*$");

    private TtsTextCleaner() {
    }

    public static String cleanForSpeech(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String text = raw.replace("\r\n", "\n").replace('\r', '\n');
        // 1. Heal English hyphenated line breaks & strip noisy URLs before line splitting
        text = HYPHEN_BREAK.matcher(text).replaceAll("$1$2");
        text = URL_PATTERN.matcher(text).replaceAll("");

        String[] rawLines = text.split("\n", -1);
        List<String> kept = new ArrayList<>();
        for (String line : rawLines) {
            String t = line.trim();
            if (t.isEmpty()) {
                if (!kept.isEmpty() && !kept.get(kept.size() - 1).isEmpty()) {
                    kept.add("");
                }
                continue;
            }
            if (isNoiseLine(t)) {
                continue;
            }
            kept.add(t);
        }

        // 2. Join mid-sentence hard line wraps while preserving real paragraph breaks
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < kept.size(); i++) {
            String cur = kept.get(i);
            if (cur.isEmpty()) {
                if (out.length() > 0 && !endsWithDoubleNewline(out)) {
                    out.append("\n\n");
                }
                continue;
            }
            if (out.length() == 0 || endsWithDoubleNewline(out)) {
                out.append(cur);
            } else {
                String prev = kept.get(i - 1);
                if (looksLikeHeading(prev) || looksLikeHeading(cur) || TERMINAL_PUNCT.matcher(prev).find()) {
                    out.append("\n\n").append(cur);
                } else if (isCjk(prev.charAt(prev.length() - 1)) || isCjk(cur.charAt(0))) {
                    out.append(cur);
                } else {
                    out.append(' ').append(cur);
                }
            }
        }
        return out.toString().trim();
    }

    static boolean isNoiseLine(String trimmed) {
        if (DECORATIVE_LINE.matcher(trimmed).matches()) return true;
        if (BARE_PAGE_NUM.matcher(trimmed).matches()) return true;
        if (PAGE_OF_PATTERN.matcher(trimmed).matches()) return true;
        if (ZH_PAGE_NUM.matcher(trimmed).matches()) return true;
        if (RATIO_PAGE_NUM.matcher(trimmed).matches()) return true;
        return false;
    }

    public static boolean looksLikeHeading(String line) {
        if (line == null) return false;
        String t = line.trim();
        if (t.isEmpty() || t.length() > 42) return false;
        if (TERMINAL_PUNCT.matcher(t).find()) return false;
        String lower = t.toLowerCase(java.util.Locale.US);
        if (lower.startsWith("chapter ") || lower.startsWith("part ") || lower.startsWith("section ")) {
            return true;
        }
        if (t.startsWith("第") && (t.contains("章") || t.contains("节") || t.contains("回") || t.contains("卷"))) {
            return true;
        }
        return false;
    }

    private static boolean endsWithDoubleNewline(StringBuilder sb) {
        int n = sb.length();
        return n >= 2 && sb.charAt(n - 1) == '\n' && sb.charAt(n - 2) == '\n';
    }

    private static boolean isCjk(char ch) {
        Character.UnicodeBlock b = Character.UnicodeBlock.of(ch);
        return b == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || b == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS
                || b == Character.UnicodeBlock.HIRAGANA
                || b == Character.UnicodeBlock.KATAKANA
                || b == Character.UnicodeBlock.HANGUL_SYLLABLES;
    }
}
