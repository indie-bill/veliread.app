package com.foobnix.ui2.share;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.foobnix.android.utils.Apps;
import com.foobnix.android.utils.LOG;
import com.foobnix.model.AppProfile;
import com.foobnix.model.AppState;
import com.foobnix.pdf.info.IMG;
import com.foobnix.pdf.info.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Previews a quote card and lets the reader flip between the six layouts before sharing.
 *
 * <p>The card is rendered on the spot; nothing is uploaded. The book's own cover is loaded
 * for the two layouts that feature one, and every layout degrades to a cinnabar plate when
 * there is no cover, which is the behaviour the approved designs describe.
 */
public class ShareCardDialog {

    private static Dialog dialog;

    public static void show(final Activity activity, String quote, final String title,
                            final String author, final String bookPath) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        final String text = quote == null ? "" : quote.trim();
        if (text.length() == 0) {
            return;
        }
        try {
            final ShareQuoteCard.Texts texts = new ShareQuoteCard.Texts();
            // No cut-off: the renderer fits the whole selection, however long it is.
            texts.quote = text;
            texts.title = title == null ? "" : title;
            texts.author = author == null ? "" : author;
            texts.chapter = "";
            texts.intro = activity.getString(R.string.share_card_intro);
            texts.scan = activity.getString(R.string.share_card_scan);
            texts.url = ShareQuoteCard.PLAY_STORE_URL;
            texts.urlLabel = "Google Play · VeliRead";
            texts.exLibris = AppState.get() != null && AppState.get().exLibrisName != null
                    ? AppState.get().exLibrisName : "";
            ShareQuoteCard.fillDates(texts, activity);

            final ShareStudioL10n.Labels l10n = ShareStudioL10n.of(activity);

            dialog = new Dialog(activity, R.style.DialogRoundLight);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_share_card);
            dialog.setCanceledOnTouchOutside(true);
            dialog.setOnDismissListener(d -> dialog = null);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                WindowManager.LayoutParams wlp = dialog.getWindow().getAttributes();
                wlp.width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.92f);
                wlp.height = WindowManager.LayoutParams.WRAP_CONTENT;
                dialog.getWindow().setAttributes(wlp);
            }

            final ImageView preview = dialog.findViewById(R.id.cardPreview);
            final TextView share = dialog.findViewById(R.id.cardShare);
            final TextView saveToGallery = dialog.findViewById(R.id.cardSave);
            final TextView copyCaption = dialog.findViewById(R.id.cardCopyCaption);
            final TextView exportVideoBtn = dialog.findViewById(R.id.cardExportVideo);
            final TextView cancel = dialog.findViewById(R.id.cardCancel);
            final TextView editQuote = dialog.findViewById(R.id.cardEditQuote);
            final TextView exLibrisBtn = dialog.findViewById(R.id.cardExLibris);
            final TextView studioTitle = dialog.findViewById(R.id.cardStudioTitle);
            final TextView ratioLabel = dialog.findViewById(R.id.ratioLabel);
            if (ratioLabel != null) {
                ratioLabel.setText(l10n.ratio);
            }
            if (copyCaption != null) {
                copyCaption.setText(ShareStudioL10n.copyCaptionLabel(activity));
            }
            final TextView[] chips = {
                    dialog.findViewById(R.id.cardT0), dialog.findViewById(R.id.cardT1),
                    dialog.findViewById(R.id.cardT2), dialog.findViewById(R.id.cardT3),
                    dialog.findViewById(R.id.cardT4), dialog.findViewById(R.id.cardT5),
                    dialog.findViewById(R.id.cardT6), dialog.findViewById(R.id.cardT7),
                    dialog.findViewById(R.id.cardT8), dialog.findViewById(R.id.cardT9)};
            for (int i = 0; i < chips.length && i < l10n.editions.length; i++) {
                if (chips[i] != null) {
                    chips[i].setText(l10n.editions[i]);
                }
            }
            final TextView[] ratios = {
                    dialog.findViewById(R.id.ratio45),
                    dialog.findViewById(R.id.ratio916),
                    dialog.findViewById(R.id.ratio11)};
            final TextView toggleGrain = dialog.findViewById(R.id.toggleGrain);
            final TextView toggleSeal = dialog.findViewById(R.id.toggleSeal);
            final TextView toggleQr = dialog.findViewById(R.id.toggleQr);

            int start = AppState.get().shareCardTemplate;
            if (start < 0 || start >= ShareQuoteCard.TEMPLATE_COUNT) {
                start = ShareQuoteCard.T_BROADSHEET;
            }
            final int[] current = {start};
            final Bitmap[] cover = {null};
            final ShareQuoteCard.Options opts = new ShareQuoteCard.Options();

            final Runnable updateHeader = () -> {
                if (studioTitle != null) {
                    studioTitle.setText(String.format(Locale.US, l10n.editionFmt,
                            current[0] + 1, ShareQuoteCard.TEMPLATE_COUNT));
                }
            };

            final View.OnClickListener openEditor = v -> {
                android.app.AlertDialog.Builder eb = new android.app.AlertDialog.Builder(activity, R.style.DialogRoundLight);
                eb.setTitle(R.string.edit);
                final android.widget.EditText input = new android.widget.EditText(activity);
                input.setText(texts.quote);
                input.setSelection(texts.quote.length());
                input.setMinLines(3);
                input.setMaxLines(8);
                int pad = com.foobnix.android.utils.Dips.dpToPx(18);
                android.widget.FrameLayout box = new android.widget.FrameLayout(activity);
                box.setPadding(pad, com.foobnix.android.utils.Dips.dpToPx(8), pad, com.foobnix.android.utils.Dips.dpToPx(4));
                box.addView(input);
                eb.setView(box);
                eb.setNegativeButton(R.string.cancel, (d, which) -> d.dismiss());
                eb.setPositiveButton(R.string.ok, (d, which) -> {
                    String updated = input.getText() == null ? "" : input.getText().toString().trim();
                    if (!updated.isEmpty()) {
                        texts.quote = updated;
                        render(preview, texts, current[0], cover[0], opts);
                    }
                });
                eb.show();
            };
            if (editQuote != null) {
                editQuote.setOnClickListener(openEditor);
            }
            if (exLibrisBtn != null) {
                exLibrisBtn.setOnClickListener(v -> {
                    boolean isZh = ShareQuoteCard.activeLocale(activity) != null
                            && "zh".equalsIgnoreCase(ShareQuoteCard.activeLocale(activity).getLanguage());
                    android.app.AlertDialog.Builder eb = new android.app.AlertDialog.Builder(activity, R.style.DialogRoundLight);
                    eb.setTitle(isZh ? "定制我的专属藏书印" : "Personal Ex Libris Seal");
                    final android.widget.EditText input = new android.widget.EditText(activity);
                    input.setSingleLine(true);
                    input.setHint(isZh ? "输入署名或笔名（留空隐藏）" : "Your name or pen name (blank to hide)");
                    input.setText(texts.exLibris == null ? "" : texts.exLibris);
                    input.setSelection(input.getText().length());
                    int pad = com.foobnix.android.utils.Dips.dpToPx(18);
                    android.widget.FrameLayout box = new android.widget.FrameLayout(activity);
                    box.setPadding(pad, com.foobnix.android.utils.Dips.dpToPx(8), pad, com.foobnix.android.utils.Dips.dpToPx(4));
                    box.addView(input);
                    eb.setView(box);
                    eb.setNegativeButton(R.string.cancel, (d, which) -> d.dismiss());
                    eb.setPositiveButton(R.string.ok, (d, which) -> {
                        String val = input.getText() == null ? "" : input.getText().toString().trim();
                        if (val.length() > 24) val = val.substring(0, 24);
                        texts.exLibris = val;
                        if (AppState.get() != null) {
                            AppState.get().exLibrisName = val;
                            if (AppProfile.syncState != null) {
                                try {
                                    com.foobnix.android.utils.IO.writeObjSync(AppProfile.syncState, AppState.get());
                                } catch (Throwable ignored) {}
                            }
                        }
                        render(preview, texts, current[0], cover[0], opts);
                    });
                    eb.show();
                });
            }
            preview.setOnClickListener(openEditor);

            for (int i = 0; i < chips.length; i++) {
                if (chips[i] == null) {
                    continue;
                }
                final int template = i;
                chips[i].setOnClickListener(v -> {
                    if (template >= ShareQuoteCard.TEMPLATE_COUNT || template == current[0]) {
                        return;
                    }
                    current[0] = template;
                    updateHeader.run();
                    render(preview, texts, template, cover[0], opts);
                    styleChips(chips, template);
                });
            }
            for (int i = 0; i < ratios.length; i++) {
                if (ratios[i] == null) continue;
                final int ratio = i;
                ratios[i].setOnClickListener(v -> {
                    if (opts.ratio == ratio) return;
                    opts.ratio = ratio;
                    styleRatios(ratios, ratio);
                    render(preview, texts, current[0], cover[0], opts);
                });
            }
            if (toggleGrain != null) {
                toggleGrain.setOnClickListener(v -> {
                    opts.cottonGrain = !opts.cottonGrain;
                    styleToggle(toggleGrain, l10n.grain, opts.cottonGrain);
                    render(preview, texts, current[0], cover[0], opts);
                });
            }
            if (toggleSeal != null) {
                toggleSeal.setOnClickListener(v -> {
                    opts.showDate = !opts.showDate;
                    styleToggle(toggleSeal, l10n.date, opts.showDate);
                    render(preview, texts, current[0], cover[0], opts);
                });
            }
            if (toggleQr != null) {
                toggleQr.setOnClickListener(v -> {
                    opts.showQr = !opts.showQr;
                    styleToggle(toggleQr, l10n.qr, opts.showQr);
                    render(preview, texts, current[0], cover[0], opts);
                });
            }

            updateHeader.run();
            styleChips(chips, current[0]);
            styleRatios(ratios, opts.ratio);
            styleToggle(toggleGrain, l10n.grain, opts.cottonGrain);
            styleToggle(toggleSeal, l10n.date, opts.showDate);
            styleToggle(toggleQr, l10n.qr, opts.showQr);
            render(preview, texts, current[0], cover[0], opts);

            share.setOnClickListener(v -> {
                rememberTemplate(current[0]);
                shareBitmap(activity, texts, current[0], cover[0], opts);
                dismiss();
                onCardExported(activity);
            });
            saveToGallery.setOnClickListener(v -> {
                rememberTemplate(current[0]);
                Bitmap card = ShareQuoteCard.create(activity, texts, current[0], cover[0], opts).render();
                boolean saved = saveToAlbum(activity, card);
                if (card != null && !card.isRecycled()) {
                    card.recycle();
                }
                if (saved) {
                    Toast.makeText(activity, R.string.success, Toast.LENGTH_SHORT).show();
                    onCardExported(activity);
                } else {
                    Toast.makeText(activity, R.string.fail, Toast.LENGTH_SHORT).show();
                }
            });
            if (copyCaption != null) {
                copyCaption.setOnClickListener(v -> {
                    try {
                        String caption = buildShareCaption(activity, texts, current[0]);
                        android.content.ClipboardManager cm = (android.content.ClipboardManager)
                                activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(android.content.ClipData.newPlainText("VeliRead", caption));
                            Toast.makeText(activity, activity.getString(R.string.success) + " \u2713",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable e) {
                        LOG.e(e);
                    }
                });
            }
            if (exportVideoBtn != null) {
                exportVideoBtn.setOnClickListener(v -> {
                    rememberTemplate(current[0]);
                    com.foobnix.veliread.ui.VeliReadLabDialogs.exportQuoteVideo(
                            activity, texts.quote, texts.title, texts.author, current[0]);
                });
            }
            cancel.setOnClickListener(v -> dismiss());
            dialog.show();

            if (bookPath != null && bookPath.length() > 0) {
                loadCover(activity, bookPath, bitmap -> {
                    if (bitmap == null) {
                        return;
                    }
                    cover[0] = bitmap;
                    if (dialog != null && dialog.isShowing()) {
                        render(preview, texts, current[0], bitmap, opts);
                    }
                });
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static void loadCover(final Activity activity, final String bookPath,
                                  final IMG.ResourceReady ready) {
        // Two attempts. The image loader knows the app's own pipeline; when it has nothing
        // for this file (a hand-made EPUB is enough to confuse it), decode the archive here.
        try {
            IMG.getCoverPageWithEffect(activity, bookPath, bitmap -> {
                if (bitmap != null) {
                    LOG.d("ShareCard cover for", bookPath, bitmap.getWidth() + "x" + bitmap.getHeight());
                    runOnUi(activity, ready, bitmap);
                    return;
                }
                LOG.d("ShareCard cover for", bookPath, "loader empty, trying the archive");
                loadCoverFromArchive(activity, bookPath, ready);
            }).submit();
        } catch (Throwable e) {
            LOG.e(e);
            loadCoverFromArchive(activity, bookPath, ready);
        }
    }

    /** EPUB and CBZ are ZIP archives: the cover is simply the first sensible image inside. */
    private static void loadCoverFromArchive(final Activity activity, final String bookPath,
                                             final IMG.ResourceReady ready) {
        new Thread(() -> {
            Bitmap bitmap = null;
            try {
                java.util.zip.ZipFile zip = new java.util.zip.ZipFile(bookPath);
                java.util.zip.ZipEntry chosen = null;
                java.util.Enumeration<? extends java.util.zip.ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    java.util.zip.ZipEntry entry = entries.nextElement();
                    String name = entry.getName().toLowerCase(Locale.ROOT);
                    if (entry.isDirectory()) continue;
                    boolean image = name.endsWith(".jpg") || name.endsWith(".jpeg")
                            || name.endsWith(".png") || name.endsWith(".webp");
                    if (!image) continue;
                    if (chosen == null) chosen = entry;
                    if (name.contains("cover")) { chosen = entry; break; }
                }
                if (chosen != null) {
                    java.io.InputStream in = zip.getInputStream(chosen);
                    byte[] bytes = readAll(in);
                    in.close();
                    if (bytes != null && bytes.length > 0) {
                        android.graphics.BitmapFactory.Options opts = new android.graphics.BitmapFactory.Options();
                        opts.inJustDecodeBounds = true;
                        android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
                        int sample = 1;
                        while (opts.outWidth / sample > 900) sample *= 2;
                        opts.inJustDecodeBounds = false;
                        opts.inSampleSize = sample;
                        bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
                    }
                }
                zip.close();
            } catch (Throwable e) {
                LOG.d("ShareCard cover archive", String.valueOf(e.getMessage()));
            }
            LOG.d("ShareCard cover archive", bookPath, bitmap == null ? "none" : bitmap.getWidth() + "x" + bitmap.getHeight());
            if (bitmap != null) {
                runOnUi(activity, ready, bitmap);
            }
        }).start();
    }

    private static byte[] readAll(java.io.InputStream in) throws java.io.IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) > 0) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    private static void runOnUi(final Activity activity, final IMG.ResourceReady ready,
                                final Bitmap bitmap) {
        activity.runOnUiThread(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                ready.onResourceReady(bitmap);
            }
        });
    }

    private static void render(ImageView preview, ShareQuoteCard.Texts texts, int template,
                               Bitmap cover, ShareQuoteCard.Options opts) {
        Bitmap card = ShareQuoteCard.create(preview.getContext(), texts, template, cover, opts).render();
        preview.setImageBitmap(card);
    }

    private static void styleRatios(TextView[] ratios, int selected) {
        for (int i = 0; i < ratios.length; i++) {
            if (ratios[i] == null) continue;
            boolean on = i == selected;
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setCornerRadius(com.foobnix.android.utils.Dips.dpToPx(999));
            if (on) {
                bg.setColor(ContextCompat.getColor(ratios[i].getContext(), R.color.vr_ink));
                ratios[i].setTextColor(ContextCompat.getColor(ratios[i].getContext(), R.color.vr_paper));
            } else {
                bg.setColor(ContextCompat.getColor(ratios[i].getContext(), R.color.vr_alabaster));
                bg.setStroke(Math.max(1, com.foobnix.android.utils.Dips.DP_1),
                        ContextCompat.getColor(ratios[i].getContext(), R.color.vr_hairline));
                ratios[i].setTextColor(ContextCompat.getColor(ratios[i].getContext(), R.color.vr_ink_secondary));
            }
            ratios[i].setBackground(bg);
        }
    }

    private static void styleToggle(TextView view, String label, boolean on) {
        if (view == null) return;
        view.setText((on ? "\u25CF " : "\u25CB ") + label);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setCornerRadius(com.foobnix.android.utils.Dips.dpToPx(10));
        if (on) {
            bg.setColor(0x14B83B28);
            bg.setStroke(Math.max(1, com.foobnix.android.utils.Dips.DP_1),
                    ContextCompat.getColor(view.getContext(), R.color.vr_cinnabar));
            view.setTextColor(ContextCompat.getColor(view.getContext(), R.color.vr_cinnabar));
            view.setTypeface(null, android.graphics.Typeface.BOLD);
        } else {
            bg.setColor(ContextCompat.getColor(view.getContext(), R.color.vr_alabaster));
            bg.setStroke(Math.max(1, com.foobnix.android.utils.Dips.DP_1),
                    ContextCompat.getColor(view.getContext(), R.color.vr_hairline));
            view.setTextColor(ContextCompat.getColor(view.getContext(), R.color.vr_ink_secondary));
            view.setTypeface(null, android.graphics.Typeface.NORMAL);
        }
        view.setBackground(bg);
    }

    /** Tactile material-swatch chips reflecting all 10 timeless museum editions. */
    private static void styleChips(TextView[] chips, int selected) {
        int[] fills = {
                0xFFFAF8F3, // 0 Broadsheet
                0xFFC0492E, // 1 Classic Cloth
                0xFFFFFFFF, // 2 Margin
                0xFF161412, // 3 Nocturne
                0xFFA63424, // 4 Cinnabar
                0xFFF4F2EC, // 5 Swiss Grid
                0xFF172536, // 6 Oxford Navy
                0xFF1A2E25, // 7 Botanical Forest
                0xFFF2E8D2, // 8 Chapbook Vellum
                0xFFEAE7DF  // 9 Gallery Mat
        };
        int[] inks = {
                0xFF1B1917, // 0 Broadsheet
                0xFFFAF6EE, // 1 Classic Cloth
                0xFF1A1816, // 2 Margin
                0xFFF0EAE0, // 3 Nocturne
                0xFFFCF7F0, // 4 Cinnabar
                0xFF141311, // 5 Swiss Grid
                0xFFC6A76C, // 6 Oxford Navy (antique brass ink)
                0xFFF3EFE4, // 7 Botanical Forest
                0xFF221A13, // 8 Chapbook Vellum
                0xFF191715  // 9 Gallery Mat
        };
        for (int i = 0; i < chips.length; i++) {
            if (chips[i] == null || i >= fills.length) {
                continue;
            }
            boolean on = i == selected;
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setCornerRadius(com.foobnix.android.utils.Dips.dpToPx(10));
            bg.setColor(fills[i]);
            int strokeW = com.foobnix.android.utils.Dips.dpToPx(on ? 2 : 1);
            int strokeColor = on
                    ? ContextCompat.getColor(chips[i].getContext(), R.color.vr_cinnabar)
                    : ContextCompat.getColor(chips[i].getContext(), R.color.vr_hairline);
            bg.setStroke(strokeW, strokeColor);
            chips[i].setBackground(bg);
            chips[i].setTextColor(inks[i]);
            chips[i].setTypeface(null, on ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        }
    }

    /**
     * Writes the preview into the app's external files directory, so a verification run can
     * pull the exact bitmap the device produced instead of judging a scaled screenshot.
     */
    private static void exportForVerification(android.content.Context context, Bitmap card, int template) {
        try {
            File dir = context.getExternalFilesDir("cards");
            if (dir == null) {
                return;
            }
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            File out = new File(dir, "card-" + (template + 1) + ".png");
            try (FileOutputStream stream = new FileOutputStream(out)) {
                card.compress(Bitmap.CompressFormat.PNG, 100, stream);
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static void rememberTemplate(int template) {
        try {
            AppState.get().shareCardTemplate = template;
            if (AppProfile.syncState != null) {
                com.foobnix.android.utils.IO.writeObjSync(AppProfile.syncState, AppState.get());
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    /**
     * Writes the card into the phone's gallery.
     *
     * <p>On Android 10 and later this uses MediaStore with a relative path, which needs no
     * permission at all and puts the file in Pictures/VeliRead. Older releases insert through
     * MediaStore's data column and then ask the media scanner to index the file; the write
     * permission is already declared for those versions.
     */
    private static boolean saveToAlbum(Activity activity, Bitmap card) {
        String name = "veliread-quote-" + System.currentTimeMillis() + ".png";
        ContentResolver resolver = activity.getContentResolver();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            values.put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/VeliRead");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = null;
            try {
                uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                try (OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null || !card.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        resolver.delete(uri, null, null);
                        return false;
                    }
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.Images.Media.IS_PENDING, 0);
                resolver.update(uri, done, null, null);
                return true;
            } catch (Throwable e) {
                LOG.e(e);
                if (uri != null) {
                    try {
                        resolver.delete(uri, null, null);
                    } catch (Throwable ignored) {
                    }
                }
                return false;
            }
        }
        // Android 7-9: write into the public Pictures folder, then have it indexed.
        try {
            File dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES), "VeliRead");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            File file = new File(dir, name);
            try (FileOutputStream out = new FileOutputStream(file)) {
                if (!card.compress(Bitmap.CompressFormat.PNG, 100, out)) return false;
            }
            MediaScannerConnection.scanFile(activity, new String[]{file.getAbsolutePath()},
                    new String[]{"image/png"}, null);
            return true;
        } catch (Throwable e) {
            LOG.e(e);
            return false;
        }
    }

    private static void shareBitmap(Activity activity, ShareQuoteCard.Texts texts, int template,
                                    Bitmap cover, ShareQuoteCard.Options opts) {
        try {
            Bitmap card = ShareQuoteCard.create(activity, texts, template, cover, opts).render();
            File dir = new File(activity.getFilesDir(), "share");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            ShareQuoteCard.pruneOldCards(dir);
            File file = new File(dir, "quote-" + System.currentTimeMillis() + ".png");
            try (FileOutputStream out = new FileOutputStream(file)) {
                card.compress(Bitmap.CompressFormat.PNG, 95, out);
            }
            card.recycle();
            Uri uri = FileProvider.getUriForFile(activity,
                    Apps.getPackageName(activity) + ".provider", file);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(Intent.EXTRA_TEXT, buildShareCaption(activity, texts, template));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(intent, null));
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    public static final String CAPTION_PLAY_URL =
            "https://play.google.com/store/apps/details?id=cc.omnishelf.reader&referrer=utm_source%3Dcard%26utm_medium%3Dcaption%26utm_campaign%3De10";

    /** Strictly uses active App Locale 3-paragraph template with exact Google Play download link. */
    public static String buildShareCaption(android.content.Context context, ShareQuoteCard.Texts texts, int template) {
        String quote = texts == null || texts.quote == null ? "" : texts.quote.trim();
        String body;
        if (context != null) {
            try {
                body = context.getString(R.string.vr_share_caption_fixed);
            } catch (Throwable ignored) {
                body = formatCleanCaption(quote, "", "");
            }
        } else {
            body = formatCleanCaption(quote, "", "");
        }
        return "“" + quote + "”\n\n" + body + "\n" + CAPTION_PLAY_URL;
    }

    public static String buildShareCaption(ShareQuoteCard.Texts texts, int template) {
        return buildShareCaption(null, texts, template);
    }

    /**
     * Clean, deduplicated share caption with short canonical link (zero duplicate brand names,
     * zero raw UTM query strings).
     */
    public static String formatCleanCaption(String quote, String title, String author) {
        String q = quote == null ? "" : quote.trim();
        String t = title == null ? "" : title.trim();
        boolean isCjk = com.foobnix.veliread.search.FtsBookIndex.containsCjk(q + t);
        return isCjk
                ? "VeliRead：无广告、免登录、无付费墙。PDF/EPUB 等 34 种格式离线秒开，92 种语言，离线朗读。"
                : "VeliRead: No ads, no sign-in, no paywall. Open 34 formats like PDF & EPUB offline, 92 languages, read aloud.";
    }

    /**
     * Triggers Google Play's native 1-tap In-App Review sheet once, right after the reader
     * saves or shares their 2nd quote card (peak reading satisfaction, zero nag).
     * No-op on F-Droid / FOSS builds.
     */
    private static void onCardExported(final Activity activity) {
        try {
            AppState state = AppState.get();
            state.shareCardExportCount += 1;
            boolean shouldPrompt = state.shareCardExportCount >= 2
                    && !com.foobnix.model.ReviewPrompt.hasAnyReviewInteraction(activity);
            if (shouldPrompt) {
                com.foobnix.model.ReviewPrompt.markAutoPromptCompleted(activity);
            } else if (AppProfile.syncState != null) {
                com.foobnix.android.utils.IO.writeObjSync(AppProfile.syncState, state);
            }
            if (shouldPrompt && activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                mobi.librera.libgooglepro.RefiewForm.show(activity, () -> {});
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static void dismiss() {
        try {
            if (dialog != null && dialog.isShowing()) {
                dialog.dismiss();
            }
        } catch (Throwable ignored) {
        }
        dialog = null;
    }

}
