package com.foobnix.veliread.search;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/**
 * Low-priority WorkManager job that updates the local SQLite FTS5 book index while charging.
 * Never holds any manual PARTIAL_WAKE_LOCK; skips oversized scanned PDFs with no text layer.
 */
public final class FtsIndexWorker extends Worker {

    private static final String UNIQUE_NAME = "veliread_fts_index_work";

    public FtsIndexWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    public static void enqueueWhenCharging(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiresCharging(true)
                .setRequiresBatteryNotLow(true)
                .build();
        OneTimeWorkRequest req = new OneTimeWorkRequest.Builder(FtsIndexWorker.class)
                .setConstraints(constraints)
                .build();
        WorkManager.getInstance(context)
                .enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.KEEP, req);
    }

    @NonNull
    @Override
    public Result doWork() {
        FtsBookIndex index = new FtsBookIndex(getApplicationContext());
        try {
            // Sync real library metadata and highlights/annotations into local FTS index.
            index.getWritableDatabase();
            index.syncLibraryData();
            return Result.success();
        } catch (Throwable t) {
            return Result.retry();
        } finally {
            index.close();
        }
    }
}
