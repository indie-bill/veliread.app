package com.foobnix.veliread.knowledge;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Open, lock-in-free knowledge workflow exporter:
 * 1. Obsidian / standard Markdown (.md) with YAML frontmatter grouped by chapter.
 * 2. Anki flashcard TSV (.txt) and Anki package (.apkg ZIP container).
 */
public final class KnowledgeExportManager {

    public static final class HighlightEntry {
        public final String bookTitle;
        public final String author;
        public final String chapter;
        public final int page;
        public final String quote;
        public final String note;
        public final int progressPercent;

        public HighlightEntry(String bookTitle, String author, String chapter, int page,
                              String quote, String note, int progressPercent) {
            this.bookTitle = bookTitle == null ? "" : bookTitle;
            this.author = author == null ? "" : author;
            this.chapter = (chapter == null || chapter.trim().isEmpty()) ? "General" : chapter.trim();
            this.page = Math.max(0, page);
            this.quote = quote == null ? "" : quote.trim();
            this.note = note == null ? "" : note.trim();
            this.progressPercent = Math.max(0, Math.min(100, progressPercent));
        }
    }

    private KnowledgeExportManager() {
    }

    /**
     * Renders an Obsidian-compatible Markdown note with YAML frontmatter and chapter grouping.
     */
    public static String toObsidianMarkdown(String title, String author, int progressPercent,
                                            List<HighlightEntry> highlights, Date exportDate) {
        String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(exportDate == null ? new Date() : exportDate);
        StringBuilder sb = new StringBuilder(512);
        sb.append("---\n");
        sb.append("title: \"").append(escapeYaml(title)).append("\"\n");
        sb.append("author: \"").append(escapeYaml(author)).append("\"\n");
        sb.append("exported: \"").append(dateStr).append("\"\n");
        sb.append("progress: ").append(Math.max(0, Math.min(100, progressPercent))).append("%\n");
        sb.append("source: \"VeliRead\"\n");
        sb.append("tags:\n  - reading\n  - highlights\n");
        sb.append("---\n\n");
        sb.append("# ").append(title == null ? "Untitled" : title).append("\n\n");
        if (author != null && !author.trim().isEmpty()) {
            sb.append("*").append(author.trim()).append("*\n\n");
        }

        Map<String, StringBuilder> byChapter = new LinkedHashMap<>();
        if (highlights != null) {
            for (HighlightEntry h : highlights) {
                StringBuilder group = byChapter.get(h.chapter);
                if (group == null) {
                    group = new StringBuilder();
                    byChapter.put(h.chapter, group);
                }
                group.append("> ").append(h.quote.replace("\n", "\n> ")).append("\n");
                if (h.page > 0) {
                    group.append("\n- Page ").append(h.page);
                } else {
                    group.append("\n- Highlight");
                }
                if (!h.note.isEmpty()) {
                    group.append(" — ").append(h.note);
                }
                group.append("\n\n");
            }
        }
        for (Map.Entry<String, StringBuilder> e : byChapter.entrySet()) {
            sb.append("## ").append(e.getKey()).append("\n\n");
            sb.append(e.getValue());
        }
        return sb.toString();
    }

    /**
     * Renders standard UTF-8 Anki tab-separated flashcards (Front \t Back \t Tags).
     */
    public static String toAnkiTsv(List<HighlightEntry> highlights) {
        StringBuilder sb = new StringBuilder(256);
        sb.append("#separator:tab\n#html:false\n#tags column:3\n");
        if (highlights != null) {
            for (HighlightEntry h : highlights) {
                String front = h.quote.replace('\t', ' ').replace('\n', ' ');
                String back = (h.note.isEmpty() ? h.bookTitle : h.note + " — " + h.bookTitle)
                        + (h.page > 0 ? " (p. " + h.page + ")" : "");
                back = back.replace('\t', ' ').replace('\n', ' ');
                String tag = "veliread " + safeTag(h.bookTitle);
                sb.append(front).append('\t').append(back).append('\t').append(tag).append('\n');
            }
        }
        return sb.toString();
    }

    /**
     * Writes an Anki-ready package archive (.apkg-compatible ZIP containing deck TSV + media JSON
     * and optional prebuilt collection.anki2 bytes when created on Android SQLite).
     */
    public static File writeAnkiPackage(File outFile, List<HighlightEntry> highlights, byte[] sqliteDbBytes)
            throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outFile))) {
            if (sqliteDbBytes != null && sqliteDbBytes.length > 0) {
                zos.putNextEntry(new ZipEntry("collection.anki2"));
                zos.write(sqliteDbBytes);
                zos.closeEntry();
            }
            zos.putNextEntry(new ZipEntry("cards.tsv"));
            zos.write(toAnkiTsv(highlights).getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            zos.putNextEntry(new ZipEntry("media"));
            zos.write("{}".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        return outFile;
    }

    public static byte[] toAnkiPackageBytes(List<HighlightEntry> highlights) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            zos.putNextEntry(new ZipEntry("cards.tsv"));
            zos.write(toAnkiTsv(highlights).getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
            zos.putNextEntry(new ZipEntry("media"));
            zos.write("{}".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        return baos.toByteArray();
    }

    /**
     * Returns the single book title when all highlights come from one book, or the provided
     * collection title when highlights span multiple books.
     */
    public static String resolveExportTitle(List<HighlightEntry> highlights, String collectionTitle) {
        if (highlights == null || highlights.isEmpty()) {
            return collectionTitle == null ? "VeliRead Highlights" : collectionTitle;
        }
        String firstBook = null;
        for (HighlightEntry h : highlights) {
            if (h == null || h.bookTitle == null || h.bookTitle.trim().isEmpty()) continue;
            String bt = h.bookTitle.trim();
            if (firstBook == null) {
                firstBook = bt;
            } else if (!firstBook.equals(bt)) {
                return collectionTitle == null ? "VeliRead Highlights" : collectionTitle;
            }
        }
        return firstBook != null ? firstBook : (collectionTitle == null ? "VeliRead Highlights" : collectionTitle);
    }

    /**
     * Writes a standard UTF-8 Anki tab-separated flashcard file (.tsv) that AnkiDroid and
     * Anki Desktop import directly without requiring a prebuilt collection.anki2 SQLite DB.
     */
    public static File writeAnkiTsvFile(File outFile, List<HighlightEntry> highlights) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write(toAnkiTsv(highlights).getBytes(StandardCharsets.UTF_8));
        }
        return outFile;
    }

    public static File writeMarkdownFile(File outFile, String title, String author, int progressPercent,
                                         List<HighlightEntry> highlights, Date exportDate) throws IOException {
        String md = toObsidianMarkdown(title, author, progressPercent, highlights, exportDate);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write(md.getBytes(StandardCharsets.UTF_8));
        }
        return outFile;
    }

    private static String escapeYaml(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String safeTag(String s) {
        if (s == null || s.trim().isEmpty()) return "book";
        return s.trim().toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
