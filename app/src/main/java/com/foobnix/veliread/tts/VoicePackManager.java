package com.foobnix.veliread.tts;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Process-wide singleton lifecycle manager for on-demand offline neural TTS voice packs.
 *
 * Guarantees:
 * - Concurrent per-pack downloads (one stalled pack never blocks other packs).
 * - Immediate cancellation via {@link #cancel(String)}: aborts active OkHttp Call immediately,
 *   deletes {@code .part} temp file, resets state, and fires {@link ErrorCode#CANCELLED}.
 * - Fast failover (8s connect / 15s read) across verified HTTP-200 mirrors.
 * - Real-time progress (percent, downloaded/total bytes, smoothed bytes/sec) every 250ms.
 * - Structured {@link ErrorCode} reporting — ZERO raw English exceptions, URLs, or IPs
 *   are ever exposed to user-facing UI callbacks.
 */
public final class VoicePackManager {

    public enum ErrorCode {
        TIMEOUT,
        NETWORK,
        HTTP_ERROR,
        CHECKSUM_MISMATCH,
        STORAGE,
        EXTRACT_FAILED,
        CANCELLED,
        UNKNOWN
    }

    public interface DownloadListener {
        default void onConnecting(int mirrorIndex, int totalMirrors, long elapsedMs) {}
        default void onProgress(long downloadedBytes, long totalBytes) {}
        default void onProgress(long downloadedBytes, long totalBytes, long speedBytesPerSec) {
            onProgress(downloadedBytes, totalBytes);
        }
        default void onExtracting() {}
        default void onExtractingProgress(int percent) {
            onExtracting();
        }
        void onCompleted(File modelDir);
        void onError(ErrorCode code);
    }

    public static final class DownloadState {
        public volatile boolean active;
        public volatile boolean extracting;
        public volatile int extractPercent;
        public volatile boolean cancelled;
        public volatile long downloaded;
        public volatile long total;
        public volatile long speedBytesPerSec;
        public volatile long startedAtMs;
        public volatile int mirrorIndex;
        public volatile int totalMirrors;
        public volatile Call activeCall;
        public volatile DownloadListener listener;
    }

    private static final String DIR_NAME = "neural_tts";
    private static final String PREFS_NAME = "veliread_neural_tts";
    private static final String KEY_ACTIVE_PACK = "active_pack_id";

    private static volatile VoicePackManager INSTANCE;

    public static VoicePackManager get(Context context) {
        if (INSTANCE == null) {
            synchronized (VoicePackManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new VoicePackManager(context.getApplicationContext());
                }
            }
        }
        return INSTANCE;
    }

    private final Context appContext;
    private final File rootDir;
    private final OkHttpClient client;
    private final ExecutorService executor;
    private final Handler mainHandler;
    private final ConcurrentHashMap<String, DownloadState> states = new ConcurrentHashMap<>();

    private VoicePackManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.rootDir = new File(appContext.getFilesDir(), DIR_NAME);
        this.client = new OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
        this.executor = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "VeliRead-VoicePackDL");
            t.setDaemon(true);
            return t;
        });
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public boolean isDownloading(String packId) {
        DownloadState s = states.get(packId);
        return s != null && s.active;
    }

    public DownloadState getDownloadState(String packId) {
        return states.get(packId);
    }

    public int getProgressPercent(String packId) {
        DownloadState s = states.get(packId);
        if (s == null || s.total <= 0L) return 0;
        return (int) Math.min(100L, (s.downloaded * 100L) / s.total);
    }

    public void attachListener(String packId, DownloadListener listener) {
        DownloadState s = states.get(packId);
        if (s != null) {
            s.listener = listener;
        }
    }

    public void cancel(String packId) {
        if (packId == null) return;
        DownloadState s = states.get(packId);
        if (s == null) return;
        Call callToCancel;
        synchronized (s) {
            if (!s.active) return;
            s.cancelled = true;
            s.active = false;
            s.extracting = false;
            callToCancel = s.activeCall;
            s.activeCall = null;
        }
        if (callToCancel != null) {
            try {
                callToCancel.cancel();
            } catch (Throwable ignored) {
            }
        }
        VoicePack vp = NeuralTtsCatalog.findById(packId);
        if (vp != null) {
            File part = getPartFile(vp);
            if (part.exists()) {
                //noinspection ResultOfMethodCallIgnored
                part.delete();
            }
        }
        mainHandler.post(() -> {
            DownloadListener l = s.listener;
            if (l != null) l.onError(ErrorCode.CANCELLED);
        });
    }

    public void cancel() {
        for (String id : states.keySet()) {
            cancel(id);
        }
    }

    public File getPackDir(VoicePack pack) {
        return new File(rootDir, pack.id);
    }

    public File getPackFile(VoicePack pack) {
        return new File(rootDir, pack.localArchiveName());
    }

    public File getPartFile(VoicePack pack) {
        return new File(rootDir, pack.localArchiveName() + ".part");
    }

    public File findModelDir(VoicePack pack) {
        return findModelDirRecursive(getPackDir(pack));
    }

    public static File findModelDirRecursive(File dir) {
        if (dir == null || !dir.isDirectory()) return null;
        File[] children = dir.listFiles();
        if (children == null) return null;
        boolean hasOnnx = false;
        boolean hasTokens = false;
        for (File f : children) {
            if (f.isFile()) {
                String name = f.getName();
                if (name.endsWith(".onnx")) hasOnnx = true;
                if ("tokens.txt".equals(name)) hasTokens = true;
            }
        }
        if (hasOnnx && hasTokens) return dir;
        for (File f : children) {
            if (f.isDirectory()) {
                File found = findModelDirRecursive(f);
                if (found != null) return found;
            }
        }
        return null;
    }

    public boolean isInstalled(VoicePack pack) {
        return findModelDir(pack) != null;
    }

    public String getActivePackId() {
        SharedPreferences sp = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_ACTIVE_PACK, "");
    }

    public void setActivePackId(String packId) {
        SharedPreferences sp = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_ACTIVE_PACK, packId == null ? "" : packId).apply();
    }

    public void clearActivePack() {
        setActivePackId("");
    }

    public boolean deletePack(VoicePack pack) {
        if (pack.id.equals(getActivePackId())) {
            clearActivePack();
        }
        boolean ok = true;
        File dir = getPackDir(pack);
        if (dir.exists()) ok &= deleteRecursive(dir);
        File f = getPackFile(pack);
        if (f.exists()) ok &= f.delete();
        File part = getPartFile(pack);
        if (part.exists()) ok &= part.delete();
        return ok;
    }

    public void download(final VoicePack pack, final DownloadListener listener) {
        final DownloadState existingState = states.computeIfAbsent(pack.id, k -> new DownloadState());
        synchronized (existingState) {
            existingState.listener = listener;
            if (existingState.active) {
                // Already downloading — re-attach UI listener and report live progress immediately.
                if (existingState.extracting) {
                    mainHandler.post(() -> {
                        DownloadListener l = existingState.listener;
                        if (l != null) l.onExtracting();
                    });
                } else {
                    final long d = existingState.downloaded;
                    final long t = existingState.total;
                    final long spd = existingState.speedBytesPerSec;
                    final int mi = existingState.mirrorIndex;
                    final int tm = existingState.totalMirrors;
                    final long el = Math.max(0L, System.currentTimeMillis() - existingState.startedAtMs);
                    mainHandler.post(() -> {
                        DownloadListener l = existingState.listener;
                        if (l == null) return;
                        if (d > 0L) {
                            l.onProgress(d, t, spd);
                        } else {
                            l.onConnecting(mi, tm, el);
                        }
                    });
                }
                return;
            }
            existingState.active = true;
            existingState.extracting = false;
            existingState.cancelled = false;
            existingState.downloaded = 0L;
            existingState.total = pack.approxSizeBytes;
            existingState.speedBytesPerSec = 0L;
            existingState.startedAtMs = System.currentTimeMillis();
            existingState.mirrorIndex = 1;
            existingState.activeCall = null;
        }

        executor.execute(() -> {
            try {
                if (!rootDir.exists() && !rootDir.mkdirs()) {
                    postError(existingState, ErrorCode.STORAGE);
                    return;
                }
                File part = getPartFile(pack);
                File archive = getPackFile(pack);

                List<String> urls = pack.allCandidateUrls();
                existingState.totalMirrors = urls.size();
                ErrorCode lastError = ErrorCode.NETWORK;
                boolean downloadedOk = false;

                for (int idx = 0; idx < urls.size(); idx++) {
                    if (existingState.cancelled) {
                        return; // cancel() already posted CANCELLED
                    }
                    final int mirrorNum = idx + 1;
                    final int totalMirrors = urls.size();
                    existingState.mirrorIndex = mirrorNum;
                    final long elapsedMs = Math.max(0L, System.currentTimeMillis() - existingState.startedAtMs);
                    mainHandler.post(() -> {
                        if (!existingState.cancelled) {
                            DownloadListener l = existingState.listener;
                            if (l != null) l.onConnecting(mirrorNum, totalMirrors, elapsedMs);
                        }
                    });

                    String url = urls.get(idx);
                    long existing = part.exists() ? part.length() : 0L;
                    Request.Builder req = new Request.Builder()
                            .url(url)
                            .header("User-Agent", "VeliRead/2.3.1");
                    if (existing > 0L) {
                        req.header("Range", "bytes=" + existing + "-");
                    }
                    Call call = client.newCall(req.build());
                    existingState.activeCall = call;
                    try (Response response = call.execute()) {
                        if (existingState.cancelled) return;
                        if (!response.isSuccessful() && response.code() != 206) {
                            lastError = ErrorCode.HTTP_ERROR;
                            continue;
                        }
                        ResponseBody body = response.body();
                        if (body == null) {
                            lastError = ErrorCode.NETWORK;
                            continue;
                        }
                        boolean append = (response.code() == 206 && existing > 0L);
                        long contentLen = body.contentLength();
                        long total = contentLen > 0L
                                ? (contentLen + (append ? existing : 0L))
                                : pack.approxSizeBytes;
                        long downloaded = append ? existing : 0L;
                        existingState.total = total;
                        existingState.downloaded = downloaded;

                        try (InputStream in = body.byteStream();
                             FileOutputStream out = new FileOutputStream(part, append)) {
                            byte[] buf = new byte[16 * 1024];
                            int read;
                            long lastNotifyMs = System.currentTimeMillis();
                            long lastBytes = downloaded;
                            long smoothedSpeed = 0L;
                            // Notify initial state immediately
                            final long initD = downloaded;
                            final long initT = total;
                            mainHandler.post(() -> {
                                if (!existingState.cancelled) {
                                    DownloadListener l = existingState.listener;
                                    if (l != null) l.onProgress(initD, initT, 0L);
                                }
                            });
                            while ((read = in.read(buf)) != -1) {
                                if (existingState.cancelled) {
                                    return;
                                }
                                out.write(buf, 0, read);
                                downloaded += read;
                                existingState.downloaded = downloaded;
                                long now = System.currentTimeMillis();
                                long dt = now - lastNotifyMs;
                                if (dt >= 250L || downloaded >= total) {
                                    if (dt > 0L) {
                                        long instSpeed = ((downloaded - lastBytes) * 1000L) / dt;
                                        smoothedSpeed = (smoothedSpeed == 0L)
                                                ? instSpeed
                                                : (long) (smoothedSpeed * 0.65 + instSpeed * 0.35);
                                        existingState.speedBytesPerSec = Math.max(0L, smoothedSpeed);
                                    }
                                    lastNotifyMs = now;
                                    lastBytes = downloaded;
                                    final long d = downloaded;
                                    final long t = total;
                                    final long spd = existingState.speedBytesPerSec;
                                    mainHandler.post(() -> {
                                        if (!existingState.cancelled) {
                                            DownloadListener l = existingState.listener;
                                            if (l != null) l.onProgress(d, t, spd);
                                        }
                                    });
                                }
                            }
                        }
                        if (existingState.cancelled) return;
                        downloadedOk = true;
                        break;
                    } catch (SocketTimeoutException ste) {
                        if (existingState.cancelled) return;
                        lastError = ErrorCode.TIMEOUT;
                    } catch (IOException ioe) {
                        if (existingState.cancelled) return;
                        lastError = ErrorCode.NETWORK;
                    } finally {
                        if (existingState.activeCall == call) {
                            existingState.activeCall = null;
                        }
                    }
                }

                if (existingState.cancelled) return;
                if (!downloadedOk) {
                    postError(existingState, lastError);
                    return;
                }

                if (pack.sha256 != null && !pack.sha256.isEmpty()) {
                    String actual = sha256Hex(part);
                    if (!pack.sha256.equalsIgnoreCase(actual)) {
                        //noinspection ResultOfMethodCallIgnored
                        part.delete();
                        postError(existingState, ErrorCode.CHECKSUM_MISMATCH);
                        return;
                    }
                }

                if (archive.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    archive.delete();
                }
                if (!part.renameTo(archive)) {
                    postError(existingState, ErrorCode.STORAGE);
                    return;
                }

                if (existingState.cancelled) {
                    //noinspection ResultOfMethodCallIgnored
                    archive.delete();
                    return;
                }
                existingState.extracting = true;
                existingState.extractPercent = 0;
                mainHandler.post(() -> {
                    if (!existingState.cancelled) {
                        DownloadListener l = existingState.listener;
                        if (l != null) l.onExtractingProgress(0);
                    }
                });

                File targetDir = getPackDir(pack);
                if (targetDir.exists()) deleteRecursive(targetDir);
                final long[] lastExtractNotifyMs = {0L};
                try {
                    extractTarBz2Safely(archive, targetDir, pct -> {
                        existingState.extractPercent = pct;
                        long now = System.currentTimeMillis();
                        if (pct >= 100 || now - lastExtractNotifyMs[0] >= 200L) {
                            lastExtractNotifyMs[0] = now;
                            mainHandler.post(() -> {
                                if (!existingState.cancelled) {
                                    DownloadListener l = existingState.listener;
                                    if (l != null) l.onExtractingProgress(pct);
                                }
                            });
                        }
                    }, () -> existingState.cancelled);
                } catch (ExtractionCancelledException cancelledEx) {
                    //noinspection ResultOfMethodCallIgnored
                    archive.delete();
                    deleteRecursive(targetDir);
                    return;
                }
                if (existingState.cancelled) {
                    //noinspection ResultOfMethodCallIgnored
                    archive.delete();
                    deleteRecursive(targetDir);
                    return;
                }
                //noinspection ResultOfMethodCallIgnored
                archive.delete();

                File modelDir = findModelDirRecursive(targetDir);
                if (modelDir == null) {
                    postError(existingState, ErrorCode.EXTRACT_FAILED);
                    return;
                }
                if (existingState.cancelled) return;
                setActivePackId(pack.id);
                existingState.active = false;
                existingState.extracting = false;
                mainHandler.post(() -> {
                    DownloadListener l = existingState.listener;
                    if (l != null) l.onCompleted(modelDir);
                });
            } catch (IOException ioe) {
                if (!existingState.cancelled) postError(existingState, ErrorCode.EXTRACT_FAILED);
            } catch (Throwable ignored) {
                if (!existingState.cancelled) postError(existingState, ErrorCode.UNKNOWN);
            } finally {
                existingState.activeCall = null;
                existingState.active = false;
                existingState.extracting = false;
            }
        });
    }

    private void postError(DownloadState state, final ErrorCode code) {
        state.active = false;
        state.extracting = false;
        mainHandler.post(() -> {
            DownloadListener l = state.listener;
            if (l != null) l.onError(code);
        });
    }

    public interface ExtractProgressCallback {
        void onPercent(int percent);
    }

    public interface CancelCheck {
        boolean isCancelled();
    }

    public static final class ExtractionCancelledException extends IOException {
        public ExtractionCancelledException() {
            super("Extraction cancelled");
        }
    }

    /** Streams a .tar.bz2 archive into targetDir with 256KB buffers, Zip-Slip protection, progress, and instant cancel. */
    public static void extractTarBz2Safely(File tarBz2File, File targetDir) throws IOException {
        extractTarBz2Safely(tarBz2File, targetDir, null, null);
    }

    public static void extractTarBz2Safely(File tarBz2File, File targetDir, ExtractProgressCallback progress) throws IOException {
        extractTarBz2Safely(tarBz2File, targetDir, progress, null);
    }

    public static void extractTarBz2Safely(File tarBz2File, File targetDir,
                                             ExtractProgressCallback progress,
                                             CancelCheck cancelCheck) throws IOException {
        if (!targetDir.exists() && !targetDir.mkdirs()) {
            throw new IOException("Cannot create target dir");
        }
        final String canonicalDestPath = targetDir.getCanonicalPath();
        final String canonicalDest = canonicalDestPath + File.separator;
        final long totalCompressed = Math.max(1L, tarBz2File.length());
        final int BUF_SIZE = 256 * 1024;
        final long[] bytesRead = {0L};
        final int[] lastPct = {-1};

        try (FileInputStream fis = new FileInputStream(tarBz2File);
             InputStream countingIn = new InputStream() {
                 @Override
                 public int read() throws IOException {
                     if (cancelCheck != null && cancelCheck.isCancelled()) {
                         throw new ExtractionCancelledException();
                     }
                     int b = fis.read();
                     if (b >= 0) {
                         bytesRead[0]++;
                         report();
                     }
                     return b;
                 }

                 @Override
                 public int read(byte[] b, int off, int len) throws IOException {
                     if (cancelCheck != null && cancelCheck.isCancelled()) {
                         throw new ExtractionCancelledException();
                     }
                     int n = fis.read(b, off, len);
                     if (n > 0) {
                         bytesRead[0] += n;
                         report();
                     }
                     return n;
                 }

                 private void report() {
                     if (progress == null) return;
                     int pct = (int) Math.min(100L, (bytesRead[0] * 100L) / totalCompressed);
                     if (pct != lastPct[0]) {
                         lastPct[0] = pct;
                         progress.onPercent(pct);
                     }
                 }
             };
             BufferedInputStream bis = new BufferedInputStream(countingIn, BUF_SIZE);
             BZip2CompressorInputStream bzis = new BZip2CompressorInputStream(bis, true);
             BufferedInputStream bzBuf = new BufferedInputStream(bzis, BUF_SIZE);
             TarArchiveInputStream tais = new TarArchiveInputStream(bzBuf)) {
            TarArchiveEntry entry;
            byte[] buf = new byte[BUF_SIZE];
            while ((entry = tais.getNextEntry()) != null) {
                if (cancelCheck != null && cancelCheck.isCancelled()) {
                    throw new ExtractionCancelledException();
                }
                File outFile = new File(targetDir, entry.getName());
                String canonicalOut = outFile.getCanonicalPath();
                if (!canonicalOut.startsWith(canonicalDest) && !canonicalOut.equals(canonicalDestPath)) {
                    throw new IOException("Blocked unsafe archive entry");
                }
                if (entry.isDirectory()) {
                    if (!outFile.exists() && !outFile.mkdirs()) {
                        throw new IOException("Failed to create dir");
                    }
                } else {
                    File parent = outFile.getParentFile();
                    if (parent != null && !parent.exists() && !parent.mkdirs()) {
                        throw new IOException("Failed to create parent dir");
                    }
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        int n;
                        while ((n = tais.read(buf)) != -1) {
                            if (cancelCheck != null && cancelCheck.isCancelled()) {
                                throw new ExtractionCancelledException();
                            }
                            fos.write(buf, 0, n);
                        }
                    }
                }
            }
        }
    }

    public static String computeSha256(File file) throws IOException {
        return sha256Hex(file);
    }

    public static String sha256Hex(File file) throws IOException {
        try (InputStream in = new BufferedInputStream(new FileInputStream(file))) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[16 * 1024];
            int n;
            while ((n = in.read(buf)) != -1) {
                md.update(buf, 0, n);
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format(Locale.US, "%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("SHA-256 unavailable", e);
        }
    }

    private static boolean deleteRecursive(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        return f.delete();
    }
}
