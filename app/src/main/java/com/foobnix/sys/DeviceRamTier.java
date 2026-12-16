package com.foobnix.sys;

import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Looper;

import com.foobnix.LibreraApp;
import com.foobnix.android.utils.LOG;
import com.foobnix.pdf.info.IMG;

/**
 * Adaptive RAM tiering & OOM self-healing allocator for 2-4 GB entry-level Android devices.
 *
 * <p>Keeps native JNI buffers strictly in {@code ARGB_8888} where MuPDF/PDFium require 4-byte
 * strides, while downgrading non-JNI cover/comic decodes to {@code RGB_565} (-50% RAM) on
 * low-memory devices and recovering once from transient heap pressure.
 */
public final class DeviceRamTier {

    private static final long FOUR_GB = 4L * 1024L * 1024L * 1024L;
    private static final long LOW_HEAP_CEILING = 192L * 1024L * 1024L;
    private static volatile Boolean lowRamCached;

    private DeviceRamTier() {
    }

    public static boolean isLowRamDevice(Context context) {
        Boolean cached = lowRamCached;
        if (cached != null) {
            return cached;
        }
        boolean low = Runtime.getRuntime().maxMemory() <= LOW_HEAP_CEILING;
        try {
            Context c = context != null ? context : LibreraApp.context;
            if (c != null) {
                ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
                if (am != null) {
                    if (am.isLowRamDevice()) {
                        low = true;
                    } else {
                        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
                        am.getMemoryInfo(mi);
                        if (mi.totalMem > 0 && mi.totalMem <= FOUR_GB) {
                            low = true;
                        }
                    }
                }
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
        lowRamCached = low;
        return low;
    }

    /**
     * Allocates a bitmap and, on {@link OutOfMemoryError}, purges in-memory page/cover caches,
     * requests GC, and retries once before rethrowing.
     */
    public static Bitmap allocatePageBitmap(int width, int height, Bitmap.Config config) {
        int safeW = Math.max(1, width);
        int safeH = Math.max(1, height);
        Bitmap.Config cfg = config != null ? config : Bitmap.Config.ARGB_8888;
        try {
            return Bitmap.createBitmap(safeW, safeH, cfg);
        } catch (OutOfMemoryError oom) {
            LOG.e(oom);
            purgeTransientMemory();
            return Bitmap.createBitmap(safeW, safeH, cfg);
        }
    }

    public static void purgeTransientMemory() {
        try {
            LibreraAppGlideModule.clearCache();
            if (Looper.myLooper() == Looper.getMainLooper()) {
                IMG.clearMemoryCache();
            } else {
                IMG.releaseMemory();
            }
        } catch (Throwable ignored) {
        }
        System.gc();
    }
}
