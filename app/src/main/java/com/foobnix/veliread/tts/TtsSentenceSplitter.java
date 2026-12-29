package com.foobnix.veliread.tts;

import java.util.ArrayList;
import java.util.List;

/**
 * Prosody-aware natural sentence splitter for multi-language TTS.
 * Splits cleaned text into 15-60 char natural phrases/sentences and assigns semantic pause
 * durations: sentence end = 280ms, paragraph end = 550ms, chapter heading before/after = 750ms.
 */
public final class TtsSentenceSplitter {

    public static final long PAUSE_SENTENCE_MS = 280L;
    public static final long PAUSE_PARAGRAPH_MS = 550L;
    public static final long PAUSE_HEADING_MS = 750L;
    public static final int MAX_CLAUSE_CHARS = 32;

    public static final class Segment {
        public final String text;
        public final long pauseBeforeMs;
        public final long pauseAfterMs;
        public final boolean heading;

        public Segment(String text, long pauseBeforeMs, long pauseAfterMs, boolean heading) {
            this.text = text;
            this.pauseBeforeMs = pauseBeforeMs;
            this.pauseAfterMs = pauseAfterMs;
            this.heading = heading;
        }
    }

    private TtsSentenceSplitter() {
    }

    public static List<Segment> split(String cleanedText) {
        List<Segment> result = new ArrayList<>();
        if (cleanedText == null || cleanedText.trim().isEmpty()) {
            return result;
        }
        String[] paragraphs = cleanedText.split("\\n{2,}");
        for (String rawPara : paragraphs) {
            String para = rawPara.trim();
            if (para.isEmpty()) continue;

            if (TtsTextCleaner.looksLikeHeading(para)) {
                result.add(new Segment(para, PAUSE_HEADING_MS, PAUSE_HEADING_MS, true));
                continue;
            }

            List<String> sentences = splitParagraph(para);
            for (int i = 0; i < sentences.size(); i++) {
                String s = sentences.get(i).trim();
                if (s.isEmpty()) continue;
                boolean isLastInPara = (i == sentences.size() - 1);
                boolean isDialogue = s.contains("“") || s.contains("”") || s.contains("「") || s.contains("」");
                long pauseBefore = isDialogue ? 180L : 0L;
                long pauseAfter = (isLastInPara ? PAUSE_PARAGRAPH_MS : PAUSE_SENTENCE_MS) + (isDialogue ? 180L : 0L);
                result.add(new Segment(s, pauseBefore, pauseAfter, false));
            }
        }
        return result;
    }

    private static List<String> splitParagraph(String para) {
        List<String> out = new ArrayList<>();
        StringBuilder buf = new StringBuilder();
        for (int i = 0; i < para.length(); i++) {
            char ch = para.charAt(i);
            buf.append(ch);
            boolean isEnd = isSentenceEnd(ch);
            boolean isSoftBreak = isSoftClauseBreak(ch) && buf.length() >= MAX_CLAUSE_CHARS;
            if (isEnd || isSoftBreak) {
                // Keep closing quotes attached to the same sentence
                while (i + 1 < para.length() && isClosingQuote(para.charAt(i + 1))) {
                    buf.append(para.charAt(++i));
                }
                String piece = buf.toString().trim();
                if (!piece.isEmpty()) {
                    out.add(piece);
                }
                buf.setLength(0);
            }
        }
        String tail = buf.toString().trim();
        if (!tail.isEmpty()) {
            out.add(tail);
        }
        return out;
    }

    private static boolean isSentenceEnd(char ch) {
        return ch == '。' || ch == '！' || ch == '？' || ch == '.' || ch == '!' || ch == '?';
    }

    private static boolean isSoftClauseBreak(char ch) {
        return ch == '，' || ch == '；' || ch == '：' || ch == ',' || ch == ';' || ch == ':' || ch == '、';
    }

    private static boolean isClosingQuote(char ch) {
        return ch == '”' || ch == '’' || ch == '」' || ch == '』' || ch == '"' || ch == '\'' || ch == ')' || ch == '）';
    }
}
