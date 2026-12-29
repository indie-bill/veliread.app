package com.foobnix.veliread;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.foobnix.veliread.knowledge.KnowledgeExportManager;
import com.foobnix.veliread.search.FtsBookIndex;
import com.foobnix.veliread.share.QuoteVideoExporter;
import com.foobnix.veliread.ui.VeliReadLabDialogs;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Local JVM regression tests locking in the 6 app-wide production fixes:
 *   1. FTS search dedup, tab separation, FTS4 snippet column index, no fake seed data
 *   2. SM-2 independent per-highlight keys, multi-book Markdown title, real TSV Anki export
 *   3. Visual dialog hides unimplemented bionic switch & wires PDF split mode
 *   4. Quote video pre-mux buffering, stride alignment, byline ellipsize, IS_PENDING cleanup
 *   5. FileProvider paths.xml unique names, ShareCardDialog cleanup, PeakEnd isDestroyed, Manifest l10n
 */
public class AppFixesRegressionTest {

    private static String readRepoFile(String relativePath) throws Exception {
        File f = new File(relativePath);
        if (!f.exists()) {
            f = new File("..", relativePath);
        }
        byte[] bytes = Files.readAllBytes(Paths.get(f.getAbsolutePath()));
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static String stripComments(String src) {
        String noBlock = src.replaceAll("(?s)/\\*.*?\\*/", "");
        return noBlock.replaceAll("(?m)//.*$", "");
    }

    @Test
    public void ftsSearchUsesExplicitSnippetColumnAndTitleFilterAndDedup() throws Exception {
        String snippetSql = FtsBookIndex.buildFts4SnippetSql("book_fts4");
        assertTrue("FTS4 snippet must specify column index 3 (content/quote)", snippetSql.contains(", 3, "));
        assertFalse("FTS4 snippet must never expose cjk_tokens", snippetSql.contains("cjk_tokens"));

        String titleSql = FtsBookIndex.buildTitleSearchSql("book_fts4");
        assertTrue("Title search must match title", titleSql.contains("title LIKE ?"));
        assertTrue("Title search must only match author metadata at page 0", titleSql.contains("page = '0' AND content LIKE ?"));

        String ftsSrc = stripComments(readRepoFile("app/src/main/java/com/foobnix/veliread/search/FtsBookIndex.java"));
        assertTrue("FtsBookIndex must delete existing row before insert for dedup",
                ftsSrc.contains("deleteByBookPage(db, table, bookPath, page)"));
        assertTrue("FtsBookIndex must provide syncLibraryData()", ftsSrc.contains("public int syncLibraryData()"));

        String workerSrc = stripComments(readRepoFile("app/src/main/java/com/foobnix/veliread/search/FtsIndexWorker.java"));
        assertTrue("FtsIndexWorker must sync real library data", workerSrc.contains("index.syncLibraryData()"));

        String dialogsSrc = stripComments(readRepoFile("app/src/main/java/com/foobnix/veliread/ui/VeliReadLabDialogs.java"));
        assertFalse("Fake seedSampleIndexIfEmpty must be completely removed",
                dialogsSrc.contains("seedSampleIndexIfEmpty"));
        assertTrue("Search dialog must route tab 0 to searchTitles", dialogsSrc.contains("index.searchTitles("));
        assertFalse("Search dialog must not expose internal index engine enum names",
                dialogsSrc.contains("index.getActiveMode().name()"));
    }

    @Test
    public void sm2KeysAreIndependentAndKnowledgeExportHandlesMultiBookAndTsv() throws Exception {
        KnowledgeExportManager.HighlightEntry h1 = new KnowledgeExportManager.HighlightEntry(
                "Book A", "Author A", "Ch1", 10, "Quote one", "Note 1", 20);
        KnowledgeExportManager.HighlightEntry h2 = new KnowledgeExportManager.HighlightEntry(
                "Book B", "Author B", "Ch2", 25, "Quote two", "Note 2", 60);
        KnowledgeExportManager.HighlightEntry h1Copy = new KnowledgeExportManager.HighlightEntry(
                "Book A", "Author A", "Ch1", 10, "Quote one", "Note 1", 20);

        String k1 = VeliReadLabDialogs.highlightSm2KeyPrefix(h1);
        String k2 = VeliReadLabDialogs.highlightSm2KeyPrefix(h2);
        assertNotEquals("Different highlights must have independent SM-2 keys", k1, k2);
        assertEquals("Same highlight must produce a deterministic SM-2 key", k1,
                VeliReadLabDialogs.highlightSm2KeyPrefix(h1Copy));

        List<KnowledgeExportManager.HighlightEntry> single = Collections.singletonList(h1);
        assertEquals("Book A", KnowledgeExportManager.resolveExportTitle(single, "VeliRead Highlights"));

        List<KnowledgeExportManager.HighlightEntry> multi = Arrays.asList(h1, h2);
        assertEquals("VeliRead Highlights", KnowledgeExportManager.resolveExportTitle(multi, "VeliRead Highlights"));

        File tmpTsv = File.createTempFile("veliread-anki-test-", ".tsv");
        try {
            KnowledgeExportManager.writeAnkiTsvFile(tmpTsv, multi);
            String tsv = new String(Files.readAllBytes(tmpTsv.toPath()), StandardCharsets.UTF_8);
            assertTrue("TSV must include separator header", tsv.contains("#separator:tab"));
            assertTrue("TSV must include quote one", tsv.contains("Quote one\t"));
            assertTrue("TSV must include quote two", tsv.contains("Quote two\t"));
        } finally {
            //noinspection ResultOfMethodCallIgnored
            tmpTsv.delete();
        }
    }

    @Test
    public void quoteVideoExporterBuffersPreMuxSamplesAlignsStrideAndClipsByline() throws Exception {
        // Test stride-aware YUV420 conversion directly on a small 4x4 frame with stride=8, sliceHeight=6
        int w = 4, h = 4, stride = 8, sliceH = 6;
        int[] argb = new int[w * h];
        Arrays.fill(argb, 0xFFFFFFFF);
        byte[] yuv = new byte[stride * sliceH * 3 / 2];
        QuoteVideoExporter.argbToYuv420Aligned(argb, yuv, w, h, stride, sliceH, true);
        assertEquals("Y pixel (0,0) for white should be 235 (limited range)", (byte) 235, yuv[0]);
        assertEquals("Stride padding byte must remain untouched", (byte) 0, yuv[4]);

        String videoSrc = stripComments(readRepoFile("app/src/main/java/com/foobnix/veliread/share/QuoteVideoExporter.java"));
        assertTrue("Must buffer samples before muxer starts", videoSrc.contains("bufferPendingSample("));
        assertTrue("Must flush buffered samples when muxer starts", videoSrc.contains("flushPendingSamples("));
        assertTrue("Must create encoder by codecName", videoSrc.contains("MediaCodec.createByCodecName("));
        assertTrue("Must ellipsize long byline", videoSrc.contains("TextUtils.ellipsize("));
        assertTrue("Must delete pending MediaStore row on failure", videoSrc.contains("cr.delete(uri, null, null)"));

        String dialogsSrc = stripComments(readRepoFile("app/src/main/java/com/foobnix/veliread/ui/VeliReadLabDialogs.java"));
        assertTrue("exportQuoteVideo must validate model language compatibility",
                dialogsSrc.contains("neural.isTextCompatibleWithLoadedModel("));
        assertFalse("Must not use deprecated ProgressDialog", dialogsSrc.contains("ProgressDialog.show("));
    }

    @Test
    public void fileProviderPathsHaveUniqueNamesAndNoRootPath() throws Exception {
        String xml = readRepoFile("app/src/main/res/xml/paths.xml");
        assertFalse("paths.xml must not contain unsafe <root-path>", xml.contains("<root-path"));
        assertTrue("paths.xml must declare cache_exports cache-path",
                xml.contains("<cache-path") && xml.contains("name=\"cache_exports\"") && xml.contains("path=\"exports/\""));

        Matcher m = Pattern.compile("name=\"([^\"]+)\"").matcher(xml);
        Set<String> names = new HashSet<>();
        int count = 0;
        while (m.find()) {
            String n = m.group(1);
            assertTrue("Duplicate FileProvider path name: " + n, names.add(n));
            count++;
        }
        assertEquals("Expected exactly 3 unique FileProvider path entries", 3, count);
    }

    @Test
    public void shareCardPeakEndAndManifestHardeningHold() throws Exception {
        String shareSrc = stripComments(readRepoFile("app/src/main/java/com/foobnix/ui2/share/ShareCardDialog.java"));
        int renderIdx = shareSrc.indexOf("private static void render(");
        int renderEnd = shareSrc.indexOf("}", renderIdx);
        assertTrue("render() method found", renderIdx >= 0 && renderEnd > renderIdx);
        String renderBody = shareSrc.substring(renderIdx, renderEnd);
        assertFalse("render() must not synchronously write PNG via exportForVerification()",
                renderBody.contains("exportForVerification("));
        assertTrue("ShareCardDialog must clear static dialog in setOnDismissListener",
                shareSrc.contains("dialog.setOnDismissListener(d -> dialog = null)"));
        assertTrue("ShareCardDialog must recycle bitmap after saving to gallery",
                shareSrc.contains("card.recycle();"));

        String peakSrc = stripComments(readRepoFile("app/src/main/java/com/foobnix/veliread/ui/PeakEndReviewPrompt.java"));
        assertTrue("PeakEndReviewPrompt must check activity.isDestroyed()",
                peakSrc.contains("activity.isDestroyed()"));

        String manifest = readRepoFile("app/src/main/AndroidManifest.xml");
        assertTrue("DailyQuoteWidget must use localized label resource",
                manifest.contains("android:label=\"@string/vr_widget_daily_quote_label\""));
    }

    @Test
    public void redTeamMediaStoreCleanupAndDestroyedGuardsHold() throws Exception {
        String shareSrc = stripComments(readRepoFile("app/src/main/java/com/foobnix/ui2/share/ShareCardDialog.java"));
        assertTrue("ShareCardDialog must delete pending MediaStore row when openOutputStream or compress fails",
                shareSrc.contains("resolver.delete(uri, null, null);\n                        return false;")
                        || shareSrc.contains("resolver.delete(uri, null, null);"));

        String[] guardedFiles = {
                "app/src/main/java/com/foobnix/ui2/share/ShareCardDialog.java",
                "app/src/main/java/com/foobnix/ui2/share/ReadingStatsDialog.java",
                "app/src/main/java/com/foobnix/ui2/share/BookFinishedDialog.java",
                "app/src/main/java/com/foobnix/ui2/share/SpeedReadDialog.java",
                "app/src/main/java/com/foobnix/veliread/ui/VeliReadLabDialogs.java",
                "app/src/main/java/com/foobnix/veliread/ui/PeakEndReviewPrompt.java"
        };
        for (String path : guardedFiles) {
            String src = stripComments(readRepoFile(path));
            for (String line : src.split("\n")) {
                if (line.contains("isFinishing()") && !line.contains("isDestroyed()")) {
                    throw new AssertionError("Missing isDestroyed() guard alongside isFinishing() in " + path + ": " + line.trim());
                }
            }
        }
    }
}
