package com.foobnix.sys;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Environment;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.Priority;
import com.bumptech.glide.Registry;
import com.bumptech.glide.annotation.GlideModule;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.DecodeFormat;
import com.bumptech.glide.load.Options;
import com.bumptech.glide.load.data.DataFetcher;
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool;
import com.bumptech.glide.load.engine.cache.DiskLruCacheFactory;
import com.bumptech.glide.load.engine.cache.InternalCacheDiskCacheFactory;
import com.bumptech.glide.load.engine.executor.GlideExecutor;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.ModelLoader;
import com.bumptech.glide.load.model.ModelLoaderFactory;
import com.bumptech.glide.load.model.MultiModelLoaderFactory;
import com.bumptech.glide.load.resource.bitmap.BitmapEncoder;
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation;
import com.bumptech.glide.module.AppGlideModule;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.signature.ObjectKey;
import com.foobnix.android.utils.LOG;

import com.foobnix.LibreraApp;
import com.foobnix.model.AppState;
import com.foobnix.pdf.info.AppsConfig;

import java.io.File;
import java.io.InputStream;
import java.security.MessageDigest;

import static com.bumptech.glide.load.engine.executor.GlideExecutor.newSourceBuilder;
import static com.foobnix.pdf.info.AppsConfig.CURRENT_BITMAP;
import static com.foobnix.pdf.info.AppsConfig.CURRENT_BITMAP_ARGB;

@GlideModule
public class LibreraAppGlideModule extends AppGlideModule {

    static Bitmap cache;
    static String path;

    /** The last page decoded is a whole page, and it outlives everything that shows it. */
    public static void clearCache() {
        path = null;
        cache = null;
    }

    final static ModelLoader<String, Bitmap> modelLoader = new ModelLoader<String, Bitmap>() {
        @Nullable
        @Override
        public LoadData<Bitmap> buildLoadData(@NonNull final String s, int width, int height, @NonNull Options options) {

            final ObjectKey sourceKey = new ObjectKey(s);

            return new LoadData<>(sourceKey, new DataFetcher<Bitmap>() {
                volatile boolean isCanced = false;

                @Override
                public void loadData(@NonNull Priority priority, @NonNull DataCallback<? super Bitmap> callback) {
                    try {

                        if (isCanced) {
                            return;
                        }
                        final Bitmap last = cache;
                        if (s.equals(path) && last != null && !last.isRecycled()) {
                            callback.onDataReady(last);
                            return;
                        }
                        LOG.d("LibreraAppGlideModule loadData", s);
                        final InputStream stream = ImageExtractor.getInstance(LibreraApp.context).getStream(s, null);
                        if (stream instanceof InputStreamBitmap) {
                            Bitmap bitmap = ((InputStreamBitmap) stream).getBitmap();
                            if (bitmap == null) {
                                //Thread.sleep(250);
                                bitmap = ImageExtractor.getInstance(LibreraApp.context).proccessOtherPage(s);
                                if (bitmap == null) {
                                    LOG.d("Bitmap-test-1-cancel", bitmap, s);
                                    callback.onDataReady(ImageExtractor.messageFileBitmap("#error null", ""));
                                    stream.close();
                                    return;
                                }
                            }

                            if (isCanced) {
                                LOG.d("Bitmap-test-1-cancel", bitmap, s);
                                bitmap.recycle();
                                stream.close();
                                return;
                            }

                            LOG.d("Bitmap-test-1", bitmap, bitmap.getWidth(), bitmap.getHeight(), bitmap.getConfig());
                            callback.onDataReady(bitmap);

                            cache = bitmap;
                            path = s;
                        } else if (stream == null) {
                            callback.onDataReady(ImageExtractor.messageFileBitmap("#error null", ""));
                        } else {
                            try {
                                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                                byte[] buf = new byte[16 * 1024];
                                int n;
                                while ((n = stream.read(buf)) != -1) {
                                    baos.write(buf, 0, n);
                                }
                                byte[] data = baos.toByteArray();
                                BitmapFactory.Options opts = new BitmapFactory.Options();
                                opts.inJustDecodeBounds = true;
                                BitmapFactory.decodeByteArray(data, 0, data.length, opts);
                                int targetW = width > 0 ? width : 1080;
                                int targetH = height > 0 ? height : 1920;
                                int sample = 1;
                                while ((opts.outWidth / sample) > targetW * 2 && (opts.outHeight / sample) > targetH * 2) {
                                    sample *= 2;
                                }
                                opts.inSampleSize = sample;
                                opts.inJustDecodeBounds = false;
                                opts.inPreferredConfig = CURRENT_BITMAP_ARGB;
                                Bitmap decoded = BitmapFactory.decodeByteArray(data, 0, data.length, opts);
                                callback.onDataReady(decoded != null ? decoded : ImageExtractor.messageFileBitmap("#error", ""));
                            } finally {
                                if (stream != null) {
                                    stream.close();
                                }
                            }
                        }
                        LOG.d("LibreraAppGlideModule onDataReady", stream);

                    } catch (Throwable e) {
                        if (e instanceof OutOfMemoryError) {
                            DeviceRamTier.purgeTransientMemory();
                        }
                        callback.onDataReady(ImageExtractor.messageFileBitmap("#error", ""));

                        LOG.e(e);
                    }

                }

                @Override
                public void cleanup() {
                    isCanced = true;
                    LOG.d("LibreraAppGlideModule cleanup", s);


                }

                @Override
                public void cancel() {
                    isCanced = true;
                    LOG.d("LibreraAppGlideModule cancel", s);

                }

                @NonNull
                @Override
                public Class<Bitmap> getDataClass() {
                    return Bitmap.class;
                }

                @NonNull
                @Override
                public DataSource getDataSource() {
                    return DataSource.LOCAL;
                }
            });
        }

        /**
         * Everything but pictures off the network: those Glide fetches and decodes itself, at the
         * size they are shown at (see OkHttpUrlLoader).
         */
        @Override
        public boolean handles(@NonNull String s) {
            LOG.d("LibreraAppGlideModule handles", s);
            return !s.startsWith("http://") && !s.startsWith("https://");
        }
    };

    public class WhiteBackgroundTransformation extends BitmapTransformation {
        @Override
        protected Bitmap transform(@NonNull BitmapPool pool, @NonNull Bitmap toTransform, int outWidth, int outHeight) {
            Bitmap result = pool.get(toTransform.getWidth(), toTransform.getHeight(), CURRENT_BITMAP_ARGB);

            if(result.hasAlpha()) {
                Canvas canvas = new Canvas(result);
                Paint paint = new Paint();
                canvas.drawColor(Color.WHITE);
                canvas.drawBitmap(toTransform, 0f, 0f, paint);
                return result;
            }else{
                return result;
            }
        }

        @Override
        public void updateDiskCacheKey(@NonNull MessageDigest messageDigest) {
            messageDigest.update("white_bg_transform".getBytes());
        }
    }

    @Override
    public void applyOptions(@NonNull Context context, @NonNull GlideBuilder builder) {
        super.applyOptions(context, builder);
        final boolean lowRam = DeviceRamTier.isLowRamDevice(context);
        builder.setDefaultRequestOptions(new RequestOptions()
                .transform(new WhiteBackgroundTransformation())
                .format(lowRam ? DecodeFormat.PREFER_RGB_565 : CURRENT_BITMAP));
        if (lowRam) {
            com.bumptech.glide.load.engine.cache.MemorySizeCalculator calculator =
                    new com.bumptech.glide.load.engine.cache.MemorySizeCalculator.Builder(context)
                            .setMemoryCacheScreens(1.0f)
                            .setBitmapPoolScreens(1.0f)
                            .build();
            builder.setMemoryCache(new com.bumptech.glide.load.engine.cache.LruResourceCache(
                    calculator.getMemoryCacheSize()));
            builder.setBitmapPool(new com.bumptech.glide.load.engine.bitmap_recycle.LruBitmapPool(
                    calculator.getBitmapPoolSize()));
        }


//        int diskCacheSizeBytes = 1024 * 1024 * 1500; // 500 MB
//        File f =  new File(Environment.getExternalStoragePublicDirectory(
//                Environment.DIRECTORY_DOWNLOADS),"LibreraCache");
//        builder.setDiskCache(new DiskLruCacheFactory(f.getPath(), diskCacheSizeBytes));


        builder.setSourceExecutor(
                newSourceBuilder()

                        .setUncaughtThrowableStrategy(GlideExecutor.UncaughtThrowableStrategy.IGNORE)
                        .setThreadCount(1)
                        //.setThreadTimeoutMillis(2000)
                        .build());


    }

    @Override
    public void registerComponents(Context context, Glide glide, Registry registry) {
        //registry.append(Bitmap.class, new BitmapEncoder(glide.getArrayPool()));
        //registry.prepend(Bitmap.class, new BitmapEncoder(glide.getArrayPool()));
        // Pictures off the network are fetched with the catalogues' own client, in place of
        // Glide's plain HttpURLConnection, and decoded by Glide at the size they are shown at.
        registry.replace(GlideUrl.class, InputStream.class, new OkHttpUrlLoader.Factory());
        registry.prepend(String.class, Bitmap.class, new ModelLoaderFactory<String, Bitmap>() {
            @NonNull
            @Override
            public ModelLoader<String, Bitmap> build(@NonNull MultiModelLoaderFactory multiFactory) {
                return modelLoader;
            }


            @Override
            public void teardown() {

            }
        });

    }


}