package com.foobnix.veliread.search;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Crash-proof local full-library search index with 3-tier automatic SQLite engine fallback:
 *   1. FTS5 (when compiled into ROM SQLite)
 *   2. FTS4 (universally available on Android / OPPO ColorOS / MIUI)
 *   3. Plain SQLite LIKE table (ultimate safety net)
 *
 * All queries and writes are wrapped in exception guards so missing SQLite modules or empty
 * libraries can never crash the app.
 */
public final class FtsBookIndex extends SQLiteOpenHelper {

    public enum EngineMode {
        FTS5,
        FTS4,
        LIKE_FALLBACK
    }

    public static final class SearchHit {
        public final String bookPath;
        public final String title;
        public final int page;
        public final String snippet;

        public SearchHit(String bookPath, String title, int page, String snippet) {
            this.bookPath = bookPath == null ? "" : bookPath;
            this.title = title == null ? "" : title;
            this.page = page;
            this.snippet = snippet == null ? "" : snippet;
        }
    }

    private static final String DB_NAME = "veliread_fts_v2.db";
    private static final int DB_VERSION = 2;
    private EngineMode activeMode = EngineMode.LIKE_FALLBACK;

    public FtsBookIndex(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    public EngineMode getActiveMode() {
        return activeMode;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        activeMode = createTablesWithFallback(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        dropAll(db);
        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        activeMode = detectActiveMode(db);
        if (activeMode == null) {
            activeMode = createTablesWithFallback(db);
        }
    }

    private static void dropAll(SQLiteDatabase db) {
        try { db.execSQL("DROP TABLE IF EXISTS book_fts"); } catch (Throwable ignored) {}
        try { db.execSQL("DROP TABLE IF EXISTS annotation_fts"); } catch (Throwable ignored) {}
        try { db.execSQL("DROP TABLE IF EXISTS book_fts4"); } catch (Throwable ignored) {}
        try { db.execSQL("DROP TABLE IF EXISTS annotation_fts4"); } catch (Throwable ignored) {}
        try { db.execSQL("DROP TABLE IF EXISTS book_like"); } catch (Throwable ignored) {}
        try { db.execSQL("DROP TABLE IF EXISTS annotation_like"); } catch (Throwable ignored) {}
    }

    private static EngineMode createTablesWithFallback(SQLiteDatabase db) {
        // Tier 1: FTS5
        try {
            db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS book_fts USING fts5("
                    + "book_path UNINDEXED, title, page UNINDEXED, content, cjk_tokens, tokenize='unicode61')");
            db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS annotation_fts USING fts5("
                    + "book_path UNINDEXED, title, page UNINDEXED, quote, note, cjk_tokens, tokenize='unicode61')");
            return EngineMode.FTS5;
        } catch (Throwable ignored) {
            dropAll(db);
        }
        // Tier 2: FTS4 (standard across ColorOS / HyperOS / OneUI / AOSP)
        try {
            db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS book_fts4 USING fts4("
                    + "book_path, title, page, content, cjk_tokens, notindexed=book_path, notindexed=page)");
            db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS annotation_fts4 USING fts4("
                    + "book_path, title, page, quote, note, cjk_tokens, notindexed=book_path, notindexed=page)");
            return EngineMode.FTS4;
        } catch (Throwable ignored) {
            dropAll(db);
        }
        // Tier 3: Plain SQLite LIKE tables
        db.execSQL("CREATE TABLE IF NOT EXISTS book_like ("
                + "book_path TEXT, title TEXT, page TEXT, content TEXT, cjk_tokens TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS annotation_like ("
                + "book_path TEXT, title TEXT, page TEXT, quote TEXT, note TEXT, cjk_tokens TEXT)");
        return EngineMode.LIKE_FALLBACK;
    }

    private static EngineMode detectActiveMode(SQLiteDatabase db) {
        try (Cursor c = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null)) {
            while (c.moveToNext()) {
                String name = c.getString(0);
                if ("book_fts".equals(name)) return EngineMode.FTS5;
                if ("book_fts4".equals(name)) return EngineMode.FTS4;
                if ("book_like".equals(name)) return EngineMode.LIKE_FALLBACK;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public void indexBookMetadata(String bookPath, String title, String author) {
        if (bookPath == null || bookPath.trim().isEmpty()) return;
        String safeTitle = (title == null || title.trim().isEmpty()) ? bookPath : title.trim();
        String safeAuthor = author == null ? "" : author.trim();
        String combined = safeAuthor.isEmpty() ? safeTitle : (safeTitle + " · " + safeAuthor);
        indexBookPage(bookPath, safeTitle, 0, combined);
    }

    public void deleteByBookPage(SQLiteDatabase db, String table, String bookPath, int page) {
        if (db == null || table == null || bookPath == null) return;
        try {
            db.delete(table, "book_path = ? AND page = ?", new String[]{bookPath, String.valueOf(page)});
        } catch (Throwable ignored) {
        }
    }

    public void indexBookPage(String bookPath, String title, int page, String text) {
        if (bookPath == null || text == null || text.trim().isEmpty()) return;
        try {
            SQLiteDatabase db = getWritableDatabase();
            String table = activeMode == EngineMode.FTS5 ? "book_fts"
                    : (activeMode == EngineMode.FTS4 ? "book_fts4" : "book_like");
            deleteByBookPage(db, table, bookPath, page);
            ContentValues cv = new ContentValues();
            cv.put("book_path", bookPath);
            cv.put("title", title == null ? "" : title);
            cv.put("page", String.valueOf(page));
            cv.put("content", text);
            cv.put("cjk_tokens", toCjkBigrams((title == null ? "" : title) + " " + text));
            db.insert(table, null, cv);
        } catch (Throwable ignored) {
        }
    }

    public void indexAnnotation(String bookPath, String title, int page, String quote, String note) {
        if (bookPath == null) return;
        try {
            SQLiteDatabase db = getWritableDatabase();
            String table = activeMode == EngineMode.FTS5 ? "annotation_fts"
                    : (activeMode == EngineMode.FTS4 ? "annotation_fts4" : "annotation_like");
            deleteByBookPage(db, table, bookPath, page);
            String combined = (quote == null ? "" : quote) + " " + (note == null ? "" : note);
            ContentValues cv = new ContentValues();
            cv.put("book_path", bookPath);
            cv.put("title", title == null ? "" : title);
            cv.put("page", String.valueOf(page));
            cv.put("quote", quote == null ? "" : quote);
            cv.put("note", note == null ? "" : note);
            cv.put("cjk_tokens", toCjkBigrams(combined));
            db.insert(table, null, cv);
        } catch (Throwable ignored) {
        }
    }

    public List<SearchHit> searchTitles(String query, int limit) {
        List<SearchHit> hits = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) return hits;
        int max = Math.max(1, limit);
        try {
            SQLiteDatabase db = getReadableDatabase();
            String table = activeMode == EngineMode.FTS5 ? "book_fts"
                    : (activeMode == EngineMode.FTS4 ? "book_fts4" : "book_like");
            String like = "%" + query.trim() + "%";
            String sql = buildTitleSearchSql(table);
            readHits(db, sql, new String[]{like, like, String.valueOf(max)}, hits);
        } catch (Throwable ignored) {
        }
        return hits;
    }

    public List<SearchHit> searchBooks(String query, int limit) {
        return querySafe(false, query, limit);
    }

    public List<SearchHit> searchAnnotations(String query, int limit) {
        return querySafe(true, query, limit);
    }

    public static String buildTitleSearchSql(String table) {
        return "SELECT book_path, title, page, content FROM " + table
                + " WHERE title LIKE ? OR (page = '0' AND content LIKE ?) LIMIT ?";
    }

    public static String buildFts4SnippetSql(String table) {
        // Explicit column index 3 points to `content` (books) or `quote` (annotations), never `cjk_tokens`.
        return "SELECT book_path, title, page, snippet(" + table + ", '[', ']', '…', 3, 14) "
                + "FROM " + table + " WHERE " + table + " MATCH ? LIMIT ?";
    }

    private List<SearchHit> querySafe(boolean isAnnotation, String rawQuery, int limit) {
        List<SearchHit> hits = new ArrayList<>();
        if (rawQuery == null || rawQuery.trim().isEmpty()) return hits;
        int max = Math.max(1, limit);
        try {
            SQLiteDatabase db = getReadableDatabase();
            if (activeMode == EngineMode.FTS5) {
                String table = isAnnotation ? "annotation_fts" : "book_fts";
                String ftsQuery = buildFtsQuery(rawQuery);
                if (!ftsQuery.isEmpty()) {
                    String sql = "SELECT book_path, title, page, snippet(" + table + ", 3, '[', ']', '…', 14) "
                            + "FROM " + table + " WHERE " + table + " MATCH ? LIMIT ?";
                    readHits(db, sql, new String[]{ftsQuery, String.valueOf(max)}, hits);
                }
            } else if (activeMode == EngineMode.FTS4) {
                String table = isAnnotation ? "annotation_fts4" : "book_fts4";
                String ftsQuery = buildFtsQuery(rawQuery);
                if (!ftsQuery.isEmpty()) {
                    readHits(db, buildFts4SnippetSql(table), new String[]{ftsQuery, String.valueOf(max)}, hits);
                }
            }
            if (hits.isEmpty()) {
                // Always provide safe LIKE fallback if FTS returns nothing or mode is LIKE_FALLBACK
                String table = isAnnotation
                        ? (activeMode == EngineMode.FTS5 ? "annotation_fts" : (activeMode == EngineMode.FTS4 ? "annotation_fts4" : "annotation_like"))
                        : (activeMode == EngineMode.FTS5 ? "book_fts" : (activeMode == EngineMode.FTS4 ? "book_fts4" : "book_like"));
                String like = "%" + rawQuery.trim() + "%";
                String sql;
                String[] args;
                if (isAnnotation) {
                    sql = "SELECT book_path, title, page, quote FROM " + table
                            + " WHERE quote LIKE ? OR note LIKE ? LIMIT ?";
                    args = new String[]{like, like, String.valueOf(max)};
                } else {
                    sql = "SELECT book_path, title, page, content FROM " + table
                            + " WHERE content LIKE ? OR title LIKE ? LIMIT ?";
                    args = new String[]{like, like, String.valueOf(max)};
                }
                readHits(db, sql, args, hits);
            }
        } catch (Throwable ignored) {
        }
        return hits;
    }

    /**
     * Synchronizes real library metadata from AppDB and real highlights/notes from
     * BookmarksData / AnnotationsData into this local index, deduplicating by (book_path, page).
     */
    public int syncLibraryData() {
        int count = 0;
        try {
            List<com.foobnix.dao2.FileMeta> books = com.foobnix.ui2.AppDB.get().getAll();
            if (books != null) {
                for (com.foobnix.dao2.FileMeta fm : books) {
                    if (fm == null || fm.getPath() == null || fm.getPath().trim().isEmpty()) continue;
                    String title = fm.getTitle();
                    if (title == null || title.trim().isEmpty()) {
                        title = new java.io.File(fm.getPath()).getName();
                    }
                    indexBookMetadata(fm.getPath(), title, fm.getAuthor());
                    count++;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            List<com.foobnix.model.AppBookmark> bms = com.foobnix.pdf.info.BookmarksData.get().getAll();
            if (bms != null) {
                for (com.foobnix.model.AppBookmark bm : bms) {
                    if (bm == null || bm.getPath() == null || bm.getText() == null || bm.getText().trim().isEmpty()) continue;
                    String title = new java.io.File(bm.getPath()).getName();
                    int page = Math.max(0, bm.getPage(0));
                    indexAnnotation(bm.getPath(), title, page, bm.getText().trim(), "");
                    count++;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            List<com.foobnix.model.AppAnnotation> anns = com.foobnix.pdf.info.AnnotationsData.get().all();
            if (anns != null) {
                for (com.foobnix.model.AppAnnotation a : anns) {
                    if (a == null || a.getPath() == null || a.text == null || a.text.trim().isEmpty()) continue;
                    String title = new java.io.File(a.getPath()).getName();
                    int page = Math.max(0, a.page);
                    indexAnnotation(a.getPath(), title, page, a.text.trim(), "");
                    count++;
                }
            }
        } catch (Throwable ignored) {
        }
        return count;
    }

    private static void readHits(SQLiteDatabase db, String sql, String[] args, List<SearchHit> out) {
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                int page = 0;
                try {
                    page = Integer.parseInt(c.getString(2));
                } catch (Throwable ignored) {
                }
                String snip = c.getString(3);
                if (snip != null && snip.length() > 120) snip = snip.substring(0, 120) + "…";
                out.add(new SearchHit(c.getString(0), c.getString(1), page, snip));
            }
        }
    }

    /**
     * Pure JVM-testable helper choosing the highest supported search engine mode.
     */
    public static EngineMode resolveFallbackMode(boolean hasFts5, boolean hasFts4) {
        if (hasFts5) return EngineMode.FTS5;
        if (hasFts4) return EngineMode.FTS4;
        return EngineMode.LIKE_FALLBACK;
    }

    public static String toCjkBigrams(String text) {
        if (text == null || text.isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        int n = text.length();
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (!isCjk(c)) continue;
            if (i + 1 < n && isCjk(text.charAt(i + 1))) {
                if (out.length() > 0) out.append(' ');
                out.append(c).append(text.charAt(i + 1));
            } else {
                if (out.length() > 0) out.append(' ');
                out.append(c);
            }
        }
        return out.toString();
    }

    public static String buildFtsQuery(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return "";
        if (containsCjk(trimmed)) {
            String bg = toCjkBigrams(trimmed);
            if (!bg.isEmpty()) return "\"" + bg.replace("\"", "") + "\"";
        }
        String safe = trimmed.toLowerCase(Locale.US).replaceAll("[\"\\*\\^\\(\\):]", " ").trim();
        if (safe.isEmpty()) return "";
        return safe + "*";
    }

    public static boolean containsCjk(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            if (isCjk(s.charAt(i))) return true;
        }
        return false;
    }

    private static boolean isCjk(char c) {
        return (c >= 0x4E00 && c <= 0x9FFF) || (c >= 0x3400 && c <= 0x4DBF)
                || (c >= 0x3040 && c <= 0x30FF) || (c >= 0xAC00 && c <= 0xD7AF);
    }
}
