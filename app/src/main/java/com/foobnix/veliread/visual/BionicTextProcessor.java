package com.foobnix.veliread.visual;

import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;

/**
 * Non-destructive Bionic / ORP (Optimal Recognition Point) text processor.
 * - Latin words: gently bolds the leading ~40% of each word to anchor saccadic eye fixations.
 * - CJK paragraphs: adds subtle bolding to the opening 2-character anchor of each sentence.
 * Original book files are never modified; toggling off simply restores plain text.
 */
public final class BionicTextProcessor {

    private BionicTextProcessor() {
    }

    public static int prefixLengthForLatinWord(int wordLen) {
        if (wordLen <= 0) return 0;
        if (wordLen == 1) return 1;
        if (wordLen <= 3) return 1;
        return Math.max(1, (int) Math.ceil(wordLen * 0.4));
    }

    /**
     * Generates HTML-formatted Bionic text (for WebView / reflow / unit testing without Android stubs).
     */
    public static String toBionicHtml(String plainText) {
        if (plainText == null || plainText.isEmpty()) return "";
        StringBuilder out = new StringBuilder(plainText.length() + 64);
        int i = 0;
        int n = plainText.length();
        boolean atSentenceStart = true;

        while (i < n) {
            char c = plainText.charAt(i);
            if (isLatinLetter(c)) {
                int start = i;
                while (i < n && isLatinLetter(plainText.charAt(i))) {
                    i++;
                }
                int wordLen = i - start;
                int lead = prefixLengthForLatinWord(wordLen);
                out.append("<b>").append(plainText, start, start + lead).append("</b>");
                if (lead < wordLen) {
                    out.append(plainText, start + lead, i);
                }
                atSentenceStart = false;
            } else if (isCjk(c)) {
                if (atSentenceStart) {
                    int end = Math.min(n, i + 2);
                    int j = i;
                    while (j < end && isCjk(plainText.charAt(j))) j++;
                    out.append("<b>").append(plainText, i, j).append("</b>");
                    i = j;
                    atSentenceStart = false;
                } else {
                    out.append(c);
                    i++;
                }
            } else {
                out.append(c);
                if (c == '\n' || c == '。' || c == '！' || c == '？' || c == '.' || c == '!' || c == '?') {
                    atSentenceStart = true;
                }
                i++;
            }
        }
        return out.toString();
    }

    public static SpannableStringBuilder toBionicSpannable(String plainText) {
        SpannableStringBuilder sb = new SpannableStringBuilder(plainText == null ? "" : plainText);
        int n = sb.length();
        int i = 0;
        boolean atSentenceStart = true;
        while (i < n) {
            char c = sb.charAt(i);
            if (isLatinLetter(c)) {
                int start = i;
                while (i < n && isLatinLetter(sb.charAt(i))) i++;
                int lead = prefixLengthForLatinWord(i - start);
                sb.setSpan(new StyleSpan(Typeface.BOLD), start, start + lead, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                atSentenceStart = false;
            } else if (isCjk(c) && atSentenceStart) {
                int j = i;
                int end = Math.min(n, i + 2);
                while (j < end && isCjk(sb.charAt(j))) j++;
                sb.setSpan(new StyleSpan(Typeface.BOLD), i, j, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                i = j;
                atSentenceStart = false;
            } else {
                if (c == '\n' || c == '。' || c == '！' || c == '？' || c == '.' || c == '!' || c == '?') {
                    atSentenceStart = true;
                }
                i++;
            }
        }
        return sb;
    }

    private static boolean isLatinLetter(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= 0x00C0 && c <= 0x024F);
    }

    private static boolean isCjk(char c) {
        return (c >= 0x4E00 && c <= 0x9FFF) || (c >= 0x3400 && c <= 0x4DBF);
    }
}
