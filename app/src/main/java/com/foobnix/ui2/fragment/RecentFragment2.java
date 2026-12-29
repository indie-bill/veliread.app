package com.foobnix.ui2.fragment;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MenuItem.OnMenuItemClickListener;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.util.Pair;
import androidx.recyclerview.widget.RecyclerView;

import com.foobnix.android.utils.Dips;
import com.foobnix.android.utils.LOG;
import com.foobnix.android.utils.ResultResponse;
import com.foobnix.android.utils.TxtUtils;
import com.foobnix.dao2.FileMeta;
import com.foobnix.ext.CacheZipUtils;
import com.foobnix.model.AppAnnotation;
import com.foobnix.model.AppData;
import com.foobnix.model.AppState;
import com.foobnix.pdf.info.AnnotationsData;
import com.foobnix.pdf.info.Clouds;
import com.foobnix.pdf.info.ExtUtils;
import com.foobnix.pdf.info.IMG;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.TintUtil;
import com.foobnix.pdf.info.view.AlertDialogs;
import com.foobnix.pdf.info.view.MyPopupMenu;
import com.foobnix.pdf.info.wrapper.PopupHelper;
import com.foobnix.sys.TempHolder;
import com.foobnix.ui2.AppDB;
import com.foobnix.ui2.adapter.DefaultListeners;
import com.foobnix.ui2.adapter.FileMetaAdapter;
import com.foobnix.ui2.share.ShareCardDialog;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Calendar;
import java.util.ArrayList;

public class RecentFragment2 extends UIFragment<FileMeta> {
    public static final Pair<Integer, Integer> PAIR = new Pair<Integer, Integer>(R.string.recent, R.drawable.ic_vr_book);
    FileMetaAdapter recentAdapter;
    ImageView onListGrid;
    View panelRecent;
    View recentChrome;
    TextView recentName;
    TextView recentCount;
    TextView brandSeal;

    // The page's two editorial cards: the book being read, and one quote from the notes.
    View currentlyReadingCard;
    View heroCoverFrame;
    ImageView heroCover;
    TextView heroCoverLetter;
    TextView heroLabel;
    TextView heroTitle;
    TextView heroMeta;
    TextView heroPage;
    TextView heroPercentText;
    TextView heroTimeLeft;
    TextView heroResumeText;
    ProgressBar heroProgress;
    FrameLayout heroPill;
    ImageView heroArrow;

    View excerptCard;
    TextView excerptLabel;
    TextView excerptText;
    TextView excerptMeta;

    View quickImportCard;
    TextView quickImportEyebrow;
    TextView quickImportTitle;
    TextView quickImportBody;
    TextView quickImportScanBtn;
    TextView quickImportFolderBtn;
    TextView quickImportClose;
    volatile boolean showQuickImport;

    // Read off the history and the marks in the background, written into the cards on the
    // UI thread. Null/empty means the card is not shown: nothing here is invented.
    volatile FileMeta heroBook;
    volatile String heroTitleText;
    volatile String heroMetaText;
    volatile String heroPageText;
    volatile int heroPercent;
    volatile boolean excerptReady;
    volatile String excerptQuote;
    volatile String excerptBookTitle;
    volatile String excerptBookAuthor;
    volatile String excerptBookPath;
    volatile int excerptPage;

    ResultResponse<FileMeta> onDeleteRecentClick = new ResultResponse<FileMeta>() {

        @Override
        public boolean onResultRecive(FileMeta result) {
            result.setIsRecent(false);
            AppDB.get().update(result);

            if (result.getPath().startsWith(CacheZipUtils.CACHE_RECENT.getPath())) {
                new File(result.getPath()).delete();
                LOG.d("Delete cache recent file", result.getPath());
            }


            AppData.get().removeRecent(result);

            populate();


            return false;
        }
    };
    Runnable clearAllRecent = new Runnable() {

        @Override
        public void run() {
            com.foobnix.pdf.info.AppsConfig.executorServiceSingle.execute(() -> {
                try {
                    AppDB.get().clearAllRecent();
                    if (CacheZipUtils.CACHE_RECENT != null) {
                        CacheZipUtils.removeFiles(CacheZipUtils.CACHE_RECENT.listFiles());
                    }
                    AppData.get().clearRecents();
                } catch (Throwable e) {
                    LOG.e(e);
                }
                if (getActivity() != null && !getActivity().isFinishing()) {
                    getActivity().runOnUiThread(() -> populate());
                }
            });
        }
    };
    int count = 0;

    @Override
    public Pair<Integer, Integer> getNameAndIconRes() {
        return PAIR;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recent, container, false);

        recyclerView = (RecyclerView) view.findViewById(R.id.recyclerView);
        panelRecent = view.findViewById(R.id.panelRecent);
        recentName = view.findViewById(R.id.recentName);
        recentChrome = view.findViewById(R.id.recentChrome);
        recentCount = view.findViewById(R.id.recentCount);
        brandSeal = view.findViewById(R.id.brandSeal);
        View.OnClickListener openJournal = v -> {
            if (getActivity() != null) {
                com.foobnix.ui2.share.ReadingStatsDialog.show(getActivity());
            }
        };
        if (brandSeal != null) {
            brandSeal.setOnClickListener(openJournal);
        }
        View kicker = view.findViewById(R.id.recentKicker);
        if (kicker != null) {
            kicker.setOnClickListener(openJournal);
        }

        currentlyReadingCard = view.findViewById(R.id.currentlyReadingCard);
        heroCoverFrame = view.findViewById(R.id.heroCoverFrame);
        heroCover = view.findViewById(R.id.heroCover);
        heroCoverLetter = view.findViewById(R.id.heroCoverLetter);
        heroLabel = view.findViewById(R.id.heroLabel);
        heroTitle = view.findViewById(R.id.heroTitle);
        heroMeta = view.findViewById(R.id.heroMeta);
        heroPage = view.findViewById(R.id.heroPage);
        heroPercentText = view.findViewById(R.id.heroPercentText);
        heroTimeLeft = view.findViewById(R.id.heroTimeLeft);
        heroResumeText = view.findViewById(R.id.heroResumeText);
        heroProgress = view.findViewById(R.id.heroProgress);
        heroPill = view.findViewById(R.id.heroPill);
        heroArrow = view.findViewById(R.id.heroArrow);

        excerptCard = view.findViewById(R.id.excerptCard);
        excerptLabel = view.findViewById(R.id.excerptLabel);
        excerptText = view.findViewById(R.id.excerptText);
        excerptMeta = view.findViewById(R.id.excerptMeta);

        quickImportCard = view.findViewById(R.id.quickImportCard);
        quickImportEyebrow = view.findViewById(R.id.quickImportEyebrow);
        quickImportTitle = view.findViewById(R.id.quickImportTitle);
        quickImportBody = view.findViewById(R.id.quickImportBody);
        quickImportScanBtn = view.findViewById(R.id.quickImportScanBtn);
        quickImportFolderBtn = view.findViewById(R.id.quickImportFolderBtn);
        quickImportClose = view.findViewById(R.id.quickImportClose);
        if (quickImportClose != null) {
            quickImportClose.setOnClickListener(v -> dismissQuickImportCard());
        }
        if (quickImportFolderBtn != null) {
            quickImportFolderBtn.setOnClickListener(v -> {
                if (getActivity() != null) {
                    com.foobnix.ui2.MainTabs2.openLibraryStoragePicker(getActivity());
                }
            });
        }
        if (quickImportScanBtn != null) {
            quickImportScanBtn.setOnClickListener(v -> onQuickImportScanClicked());
        }

        onListGrid = (ImageView) view.findViewById(R.id.onListGrid);
        {
            View gear = view.findViewById(R.id.settingsGear);
            if (gear != null) {
                gear.setOnClickListener(v -> {
                    if (getActivity() instanceof com.foobnix.ui2.MainTabs2) {
                        ((com.foobnix.ui2.MainTabs2) getActivity()).openSettingsPanel();
                    }
                });
            }
        }

        onListGrid.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                popupMenu(onListGrid);
            }
        });

        recentAdapter = new RecentFileMetaAdapter();
        recentAdapter.tempValue = FileMetaAdapter.TEMP_VALUE_FOLDER_PATH;
        bindAdapter(recentAdapter);
        bindAuthorsSeriesAdapter(recentAdapter);

        recentAdapter.setOnDeleteClickListener(onDeleteRecentClick);

        // The book the card offers and the quote it shows are the page's two targets; both
        // open what the app already opened for the same content.
        currentlyReadingCard.setOnClickListener(v -> openHeroBook());
        heroPill.setOnClickListener(v -> openHeroBook());
        excerptCard.setOnClickListener(v -> openExcerptCard());

        onGridList();
        populate();

        TintUtil.applyChromeBar(panelRecent);
        styleChrome();
        styleCards();

        TextView labVisual = view.findViewById(R.id.vrLabVisual);
        TextView labKnowledge = view.findViewById(R.id.vrLabKnowledge);
        TextView labSearch = view.findViewById(R.id.vrLabSearch);
        TextView labVoices = view.findViewById(R.id.vrLabVoices);
        if (labVisual != null) {
            labVisual.setText(R.string.vr_lab_visual);
            labVisual.setOnClickListener(v -> com.foobnix.veliread.ui.VeliReadLabDialogs.showVisualScienceDialog(getActivity()));
        }
        if (labKnowledge != null) {
            labKnowledge.setText(R.string.vr_lab_review);
            labKnowledge.setOnClickListener(v -> com.foobnix.veliread.ui.VeliReadLabDialogs.showKnowledgeAndSm2Dialog(getActivity()));
        }
        if (labSearch != null) {
            labSearch.setText(R.string.vr_lab_search);
            labSearch.setOnClickListener(v -> com.foobnix.veliread.ui.VeliReadLabDialogs.showFtsSearchDialog(getActivity()));
        }
        if (labVoices != null) {
            labVoices.setText(R.string.vr_lab_tts);
            labVoices.setOnClickListener(v -> com.foobnix.veliread.ui.VeliReadLabDialogs.showVoiceStatusDialog(getActivity()));
        }

        com.foobnix.veliread.ui.PeakEndReviewPrompt.recordAppOpen(getActivity());
        updateMicroReviewCard(view);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) {
            updateMicroReviewCard(getView());
        }
    }

    private void updateMicroReviewCard(View root) {
        if (root == null || getActivity() == null) return;
        View card = root.findViewById(R.id.vrMicroReviewCard);
        TextView quoteTv = root.findViewById(R.id.vrMicroReviewQuote);
        TextView btn = root.findViewById(R.id.vrMicroReviewBtn);
        if (card == null || quoteTv == null) return;
        try {
            java.util.List<com.foobnix.model.AppBookmark> all = com.foobnix.pdf.info.BookmarksData.get().getAll();
            String excerpt = null;
            if (all != null) {
                for (com.foobnix.model.AppBookmark bm : all) {
                    if (bm != null && bm.getText() != null && !bm.getText().trim().isEmpty()) {
                        excerpt = bm.getText().trim().replace('\n', ' ');
                        break;
                    }
                }
            }
            String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date());
            String lastDay = getActivity().getSharedPreferences("veliread_230_lab", android.content.Context.MODE_PRIVATE)
                    .getString("sm2_last_review_day", "");
            if (excerpt == null || today.equals(lastDay)) {
                card.setVisibility(View.GONE);
                return;
            }
            quoteTv.setText("“" + excerpt + "”");
            View.OnClickListener openReview = v -> {
                if (getActivity() != null) {
                    com.foobnix.veliread.ui.VeliReadLabDialogs.showKnowledgeAndSm2Dialog(getActivity());
                }
            };
            card.setOnClickListener(openReview);
            if (btn != null) btn.setOnClickListener(openReview);
            card.setVisibility(View.VISIBLE);
        } catch (Throwable ignored) {
            card.setVisibility(View.GONE);
        }
    }

    @Override
    public void onTintChanged() {
        TintUtil.applyChromeBar(panelRecent);
        styleChrome();
        styleCards();
        if (recentAdapter != null) {
            // The date heads are drawn in a type colour too; rebind so they follow the tint.
            recentAdapter.notifyDataSetChanged();
        }
    }

    /** The paper bar and its type: serif title, ink, and the count as a small secondary kicker. */
    private void styleChrome() {
        if (recentChrome != null) {
            // The layer drawable, not a flat colour: it is opaque, and UIFragment recognises
            // it as paper chrome and does not hold the page back through it.
            recentChrome.setBackground(TintUtil.chromeBarBackground());
        }
        if (recentName != null) {
            TintUtil.setSerif(recentName, true);
            recentName.setTextColor(TintUtil.chromeInk());
        }
        if (recentCount != null) {
            recentCount.setTextColor(TintUtil.chromeInkSecondary());
        }
        if (brandSeal != null) {
            TintUtil.setSerif(brandSeal, true);
            brandSeal.setTextColor(ContextCompat.getColor(brandSeal.getContext(), R.color.vr_cinnabar));
        }
    }

    /** Every colour the two cards own, in one place so a tint change repaints them all. */
    private void styleCards() {
        if (currentlyReadingCard != null) {
            currentlyReadingCard.setBackground(cardBackground());
            TintUtil.setSerif(heroTitle, true);
            heroTitle.setTextColor(inkColor());
            heroLabel.setTextColor(accentColor());
            heroMeta.setTextColor(secondaryColor());
            heroPage.setTextColor(secondaryColor());
            if (heroPercentText != null) {
                heroPercentText.setTextColor(accentColor());
            }
            if (heroTimeLeft != null) {
                heroTimeLeft.setTextColor(tertiaryColor());
            }

            if (heroCoverFrame != null) {
                TintUtil.roundCorners(heroCoverFrame, Dips.dpToPx(8));
            }
            heroCoverLetter.setBackgroundColor(accentColor());
            heroCoverLetter.setTextColor(paperColor());

            GradientDrawable pill = new GradientDrawable();
            pill.setColor(inkColor());
            pill.setCornerRadius(Dips.dpToPx(16));
            heroPill.setBackground(pill);
            if (heroResumeText != null) {
                heroResumeText.setTextColor(paperColor());
            }
            TintUtil.setTintImageNoAlpha(heroArrow, paperColor());

            heroProgress.setProgressTintList(ColorStateList.valueOf(accentColor()));
            heroProgress.setProgressBackgroundTintList(ColorStateList.valueOf(hairlineColor()));
        }
        if (excerptCard != null) {
            excerptCard.setBackground(excerptBackground());
            TintUtil.setSerif(excerptText, false);
            excerptText.setTypeface(Typeface.create(Typeface.SERIF, Typeface.ITALIC));
            excerptText.setTextColor(inkColor());
            excerptLabel.setTextColor(tertiaryColor());
            excerptMeta.setTextColor(tertiaryColor());
        }
        if (quickImportCard != null) {
            quickImportCard.setBackground(cardBackground());
            if (quickImportEyebrow != null) quickImportEyebrow.setTextColor(accentColor());
            if (quickImportTitle != null) {
                TintUtil.setSerif(quickImportTitle, true);
                quickImportTitle.setTextColor(inkColor());
            }
            if (quickImportBody != null) quickImportBody.setTextColor(secondaryColor());
            if (quickImportClose != null) quickImportClose.setTextColor(tertiaryColor());
            if (quickImportScanBtn != null) {
                GradientDrawable scanPill = new GradientDrawable();
                scanPill.setColor(inkColor());
                scanPill.setCornerRadius(Dips.dpToPx(16));
                quickImportScanBtn.setBackground(scanPill);
                quickImportScanBtn.setTextColor(paperColor());
            }
            if (quickImportFolderBtn != null) {
                GradientDrawable folderPill = new GradientDrawable();
                folderPill.setColor(paperColor());
                folderPill.setCornerRadius(Dips.dpToPx(16));
                folderPill.setStroke(Math.max(1, Dips.DP_1), hairlineColor());
                quickImportFolderBtn.setBackground(folderPill);
                quickImportFolderBtn.setTextColor(inkColor());
            }
        }
        View emptyText = getView() == null ? null : getView().findViewById(R.id.recentEmptyText);
        if (emptyText instanceof TextView) {
            ((TextView) emptyText).setTextColor(secondaryColor());
        }
    }

    private Drawable cardBackground() {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(cardColor());
        shape.setCornerRadius(Dips.dpToPx(18));
        shape.setStroke(Math.max(1, Dips.DP_1), hairlineColor());
        return shape;
    }

    /**
     * The quote card carries the cinnabar rule down its left edge. The rule is part of the
     * background rather than a child view: inset clear of the rounded corners it cannot be
     * clipped by them, and it costs the layout nothing.
     */
    private Drawable excerptBackground() {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(cardColor());
        shape.setCornerRadius(Dips.dpToPx(14));
        shape.setStroke(Math.max(1, Dips.DP_1), hairlineColor());

        GradientDrawable rule = new GradientDrawable();
        rule.setColor(accentColor());

        LayerDrawable layers = new LayerDrawable(new Drawable[]{shape, rule});
        int inset = Dips.dpToPx(13);
        layers.setLayerWidth(1, Math.max(1, Dips.dpToPx(2)));
        layers.setLayerGravity(1, Gravity.LEFT);
        layers.setLayerInsetLeft(1, 0);
        layers.setLayerInsetRight(1, 0);
        layers.setLayerInsetTop(1, inset);
        layers.setLayerInsetBottom(1, inset);
        return layers;
    }

    private boolean isNightTheme() {
        int theme = AppState.get().appTheme;
        return theme == AppState.THEME_DARK || theme == AppState.THEME_DARK_OLED;
    }

    private int resColor(int resId) {
        Context context = getContext();
        return context == null ? Color.GRAY : ContextCompat.getColor(context, resId);
    }

    private int paperColor() {
        if (isNightTheme()) {
            return resColor(R.color.vr_night_paper);
        }
        return AppState.get().appTheme == AppState.THEME_INK ? Color.WHITE : resColor(R.color.vr_paper);
    }

    private int cardColor() {
        return isNightTheme() ? resColor(R.color.vr_night_card) : resColor(R.color.vr_alabaster);
    }

    private int hairlineColor() {
        return isNightTheme() ? resColor(R.color.vr_night_hairline) : resColor(R.color.vr_hairline);
    }

    private int inkColor() {
        return isNightTheme() ? resColor(R.color.vr_night_ink) : resColor(R.color.vr_ink);
    }

    private int secondaryColor() {
        return isNightTheme() ? resColor(R.color.vr_night_secondary) : resColor(R.color.vr_ink_secondary);
    }

    private int tertiaryColor() {
        return isNightTheme() ? resColor(R.color.vr_night_secondary) : resColor(R.color.vr_ink_tertiary);
    }

    private int accentColor() {
        return isNightTheme() ? resColor(R.color.vr_cinnabar_light) : resColor(R.color.vr_cinnabar);
    }

    public boolean onBackAction() {
        return false;
    }

    @Override
    public List<FileMeta> prepareDataInBackground() {
        LOG.d("RecentFragment2","prepareDataInBackground");
        List<FileMeta> allRecent = AppData.get().getAllRecent(true);
        int oldSize = allRecent.size();
        ExtUtils.removeReadBooks(allRecent);
        count = oldSize - allRecent.size();
        prepareHero(allRecent);
        prepareExcerpt();
        showQuickImport = computeShouldShowQuickImport(allRecent);
        return allRecent;
    }

    private boolean isStarterBookPath(String path) {
        if (TxtUtils.isEmpty(path)) return true;
        return path.endsWith("VeliRead - Reader's Guide.epub")
                || path.endsWith("VeliRead - Quick Start.epub")
                || path.endsWith("veliread-quick-start.epub");
    }

    private boolean isRealUserBook(FileMeta fm) {
        if (fm == null) return false;
        Integer cus = fm.getCusType();
        if (cus != null && cus == FileMetaAdapter.DISPLAY_TYPE_DIRECTORY) {
            return false;
        }
        String path = fm.getPath();
        if (TxtUtils.isEmpty(path) || isStarterBookPath(path)) {
            return false;
        }
        if (!ExtUtils.isExteralSD(path) && !Clouds.isCloud(path)) {
            File f = new File(path);
            if (f.isDirectory()) {
                return false;
            }
        }
        return true;
    }

    private boolean computeShouldShowQuickImport(List<FileMeta> allRecent) {
        try {
            Context ctx = getContext();
            if (ctx == null) return false;
            android.content.SharedPreferences sp = ctx.getApplicationContext()
                    .getSharedPreferences("veliread_onboarding", Context.MODE_PRIVATE);
            if (sp.getBoolean("scan_banner_dismissed", false)) {
                return false;
            }
            // Never show first-launch onboarding to existing users who already have reading history
            AppState appState = AppState.get();
            if (com.foobnix.model.ReadingStats.getTotalMinutes(ctx) > 0
                    || com.foobnix.model.ReadingStats.getTotalPages(ctx) > 0
                    || (appState != null && (appState.reviewReadingSessions > 0
                    || appState.reviewPagesTurned > 0
                    || appState.shareCardExportCount > 0))) {
                return false;
            }
            if (allRecent != null) {
                for (FileMeta fm : allRecent) {
                    if (isRealUserBook(fm)) {
                        return false;
                    }
                }
            }
            long total = AppDB.get().getCount();
            if (total > 15) {
                return false;
            }
            if (total > 0) {
                List<FileMeta> dbBooks = AppDB.get().getAll();
                if (dbBooks != null) {
                    for (FileMeta fm : dbBooks) {
                        if (isRealUserBook(fm)) {
                            return false;
                        }
                    }
                }
            }
            return true;
        } catch (Throwable e) {
            LOG.e(e);
            return false;
        }
    }

    private void dismissQuickImportCard() {
        showQuickImport = false;
        if (quickImportCard != null) {
            quickImportCard.setVisibility(View.GONE);
        }
        Context ctx = getContext();
        if (ctx != null) {
            ctx.getApplicationContext()
                    .getSharedPreferences("veliread_onboarding", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("scan_banner_dismissed", true)
                    .apply();
        }
    }

    private void onQuickImportScanClicked() {
        android.app.Activity act = getActivity();
        if (act == null) return;
        if (com.foobnix.pdf.info.Android6.isPureSafMode(act)) {
            com.foobnix.ui2.MainTabs2.openLibraryStoragePicker(act);
            return;
        }
        if (com.foobnix.pdf.info.Android6.canWrite(act)) {
            com.foobnix.ui2.share.ShareStudioL10n.Onboarding copy =
                    com.foobnix.ui2.share.ShareStudioL10n.onboardingOf(act);
            android.widget.Toast.makeText(act, copy.scanningToast, android.widget.Toast.LENGTH_SHORT).show();
            dismissQuickImportCard();
            com.foobnix.work.SearchAllBooksWorker.run(act);
            org.greenrobot.eventbus.EventBus.getDefault()
                    .post(new com.foobnix.pdf.search.activity.msg.SearchMetaMsg());
        } else {
            act.getApplicationContext()
                    .getSharedPreferences("veliread_onboarding", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("pending_auto_scan", true)
                    .apply();
            com.foobnix.pdf.info.Android6.checkPermissions(act, false);
        }
    }

    private void bindQuickImportCard() {
        if (quickImportCard == null) return;
        if (!showQuickImport) {
            quickImportCard.setVisibility(View.GONE);
            return;
        }
        Context ctx = getContext();
        if (ctx != null) {
            com.foobnix.ui2.share.ShareStudioL10n.Onboarding copy =
                    com.foobnix.ui2.share.ShareStudioL10n.onboardingOf(ctx);
            if (quickImportEyebrow != null) quickImportEyebrow.setText(copy.eyebrow);
            if (quickImportTitle != null) quickImportTitle.setText(copy.title);
            if (quickImportBody != null) quickImportBody.setText(copy.body);
            boolean pureSaf = com.foobnix.pdf.info.Android6.isPureSafMode(ctx);
            if (quickImportScanBtn != null) {
                quickImportScanBtn.setText(pureSaf ? copy.folderCta : copy.scanCta);
            }
            if (quickImportFolderBtn != null) {
                quickImportFolderBtn.setText(copy.folderCta);
                quickImportFolderBtn.setVisibility(pureSaf ? View.GONE : View.VISIBLE);
            }
        }
        quickImportCard.setVisibility(View.VISIBLE);
    }

    @Override
    public void populateDataInUI(List<FileMeta> items) {
        if (recentAdapter != null) {
            recentAdapter.getItemsList().clear();
            // Avoid repeating the Hero "Continue Reading" book immediately in the shelf below
            // when there are other recent books to show — eliminates visual duplication on Home.
            List<FileMeta> shelfItems = items;
            if (items != null && items.size() > 1 && heroBook != null && TxtUtils.isNotEmpty(heroBook.getPath())) {
                String heroPath = heroBook.getPath();
                List<FileMeta> deduped = new ArrayList<FileMeta>(items.size());
                for (FileMeta fm : items) {
                    if (fm != null && heroPath.equals(fm.getPath())) {
                        continue;
                    }
                    deduped.add(fm);
                }
                if (!deduped.isEmpty()) {
                    shelfItems = deduped;
                }
            }
            recentAdapter.getItemsList().addAll(groupedByDay(shelfItems));
            recentAdapter.notifyDataSetChanged();
        }
        boolean empty = items == null || items.isEmpty();
        View emptyView = getView() == null ? null : getView().findViewById(R.id.recentEmpty);
        if (emptyView != null) {
            emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        }
        updateHeaderCount(items);
        bindHeroCard(empty);
        bindQuickImportCard();
        bindExcerptCard(empty);
    }

    private void updateHeaderCount(List<FileMeta> items) {
        if (recentCount == null) {
            return;
        }
        int size = items == null ? 0 : items.size();
        if (AppState.get().isHideReadBook) {
            recentCount.setText((size + count) + " / " + count);
        } else {
            recentCount.setText("" + size);
        }
    }

    /**
     * The one book most worth returning to: the first in the history that has been started
     * and not finished, and whose file is actually there.
     */
    private void prepareHero(List<FileMeta> recent) {
        FileMeta found = null;
        String title = null;
        String meta = null;
        String page = null;
        int percent = 0;
        if (recent != null) {
            for (FileMeta book : recent) {
                if (book == null || TxtUtils.isEmpty(book.getPath())) {
                    continue;
                }
                Float progress = book.getIsRecentProgress();
                if (progress == null || progress <= 0f || progress >= 1f) {
                    continue;
                }
                String path = book.getPath();
                if (!ExtUtils.isExteralSD(path) && !Clouds.isCloud(path) && !new File(path).exists()) {
                    continue;
                }
                percent = Math.round(progress * 100f);
                title = displayTitle(book, path);
                String ext = book.getChild() != null ? book.getChild() : book.getExt();
                String sub = displaySubtitle(book, path);
                if (TxtUtils.isNotEmpty(ext) && TxtUtils.isNotEmpty(sub) && !sub.toUpperCase().contains(ext.toUpperCase())) {
                    meta = sub + " \u00B7 " + ext.toUpperCase();
                } else {
                    meta = sub;
                }
                int pages = book.getPages() == null ? 0 : book.getPages();
                if (pages > 0) {
                    int current = (int) Math.round(progress * pages);
                    current = Math.max(1, Math.min(pages, current));
                    page = "p. " + current + " / " + pages;
                } else {
                    page = "p. 1";
                }
                found = book;
                break;
            }
        }
        heroBook = found;
        heroTitleText = title;
        heroMetaText = meta;
        heroPageText = page;
        heroPercent = percent;
    }

    private String displayTitle(FileMeta book, String path) {
        if (book != null && TxtUtils.isNotEmpty(book.getTitle())) {
            return book.getTitle();
        }
        return ExtUtils.getFileNameWithoutExt(ExtUtils.getFileName(path));
    }

    /** What the row says under the title: the author, or where the book lives if there is none. */
    private String displaySubtitle(FileMeta book, String path) {
        if (book != null && TxtUtils.isNotEmpty(book.getAuthor())) {
            return book.getAuthor();
        }
        File parent = TxtUtils.isEmpty(path) ? null : new File(path).getParentFile();
        if (parent != null && TxtUtils.isNotEmpty(parent.getName())) {
            return parent.getName();
        }
        return ExtUtils.getFileName(path);
    }

    /**
     * One quote from the newest mark the reader left on any book. The mark carries its own
     * words and page, and the book's name comes from the library when it is known.
     */
    private void prepareExcerpt() {
        excerptReady = false;
        excerptQuote = null;
        excerptBookTitle = null;
        excerptBookAuthor = null;
        excerptBookPath = null;
        excerptPage = 0;
        try {
            List<AppAnnotation> marks = AnnotationsData.get().all();
            for (AppAnnotation mark : marks) {
                if (mark == null || TxtUtils.isEmpty(mark.text)) {
                    continue;
                }
                String quote = mark.text.replace('\n', ' ').replace('\r', ' ').trim();
                if (quote.length() < 4) {
                    continue;
                }
                String path = mark.getPath();
                if (TxtUtils.isEmpty(path)) {
                    continue;
                }
                FileMeta book = null;
                try {
                    book = AppDB.get().load(path);
                } catch (Throwable e) {
                    LOG.e(e);
                }
                String title = displayTitle(book, path);
                if (TxtUtils.isEmpty(title)) {
                    continue;
                }
                excerptQuote = quote;
                excerptBookTitle = title;
                excerptBookAuthor = book == null || book.getAuthor() == null ? "" : book.getAuthor();
                excerptBookPath = path;
                excerptPage = Math.max(0, mark.page) + 1;
                excerptReady = true;
                return;
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private void bindHeroCard(boolean empty) {
        if (currentlyReadingCard == null) {
            return;
        }
        if (empty || heroBook == null || TxtUtils.isEmpty(heroTitleText)) {
            currentlyReadingCard.setVisibility(View.GONE);
            heroLabel.setVisibility(View.GONE);
            return;
        }
        currentlyReadingCard.setVisibility(View.VISIBLE);
        heroLabel.setVisibility(View.VISIBLE);
        heroTitle.setText(heroTitleText);
        heroMeta.setText(heroMetaText == null ? "" : heroMetaText);
        heroPage.setText(heroPageText == null ? "" : heroPageText);
        if (heroPercentText != null) {
            heroPercentText.setText(heroPercent + "%");
        }
        if (heroTimeLeft != null) {
            int pages = heroBook.getPages() == null ? 0 : heroBook.getPages();
            int rem = Math.max(1, (int) Math.round(pages * (1f - heroPercent / 100f) * 1.5f));
            heroTimeLeft.setText(pages > 0 ? getString(R.string.vr_min_left, rem) : getString(R.string.vr_offline_local));
        }
        heroProgress.setProgress(heroPercent);
        heroProgress.setVisibility(heroPercent > 0 ? View.VISIBLE : View.GONE);

        String letter = "";
        for (int i = 0; i < heroTitleText.length(); i++) {
            char c = heroTitleText.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                letter = ("" + c).toUpperCase();
                break;
            }
        }
        heroCoverLetter.setText(letter);
        try {
            IMG.getCoverPageWithEffect(heroCover.getContext(), heroBook.getPath(), null).into(heroCover);
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private void bindExcerptCard(boolean empty) {
        if (excerptCard == null) {
            return;
        }
        if (empty || !excerptReady || TxtUtils.isEmpty(excerptQuote)) {
            excerptCard.setVisibility(View.GONE);
            excerptLabel.setVisibility(View.GONE);
            return;
        }
        excerptCard.setVisibility(View.VISIBLE);
        excerptLabel.setVisibility(View.VISIBLE);
        excerptText.setText("\u201C" + excerptQuote + "\u201D");
        excerptMeta.setText(excerptBookTitle + "  \u00B7  P. " + excerptPage);
    }

    private void openHeroBook() {
        FileMeta book = heroBook;
        if (book == null || getActivity() == null) {
            return;
        }
        try {
            // The same entry the history rows use, so folders, clouds and SAF are handled.
            DefaultListeners.getOnItemClickListener(getActivity()).onResultRecive(book);
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private void openExcerptCard() {
        if (!excerptReady || getActivity() == null || TxtUtils.isEmpty(excerptQuote)) {
            return;
        }
        try {
            ShareCardDialog.show(getActivity(), excerptQuote, excerptBookTitle, excerptBookAuthor,
                    excerptBookPath == null ? "" : excerptBookPath);
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    public void onGridList() {
        LOG.d("onGridList");
        onGridList(AppState.get().recentMode, onListGrid, recentAdapter, null);
    }

    private void popupMenu(final ImageView onGridList) {
        MyPopupMenu p = new MyPopupMenu(getActivity(), onGridList);
        PopupHelper.addPROIcon(p, getActivity());

        List<Integer> names = Arrays.asList(R.string.list, R.string.compact, R.string.grid, R.string.cover);
        final List<Integer> icons = Arrays.asList(R.drawable.my_glyphicons_114_paragraph_justify, R.drawable.my_glyphicons_114_justify_compact, R.drawable.glyphicons_157_thumbnails, R.drawable.glyphicons_158_thumbnails_small);
        final List<Integer> actions = Arrays.asList(AppState.MODE_LIST, AppState.MODE_LIST_COMPACT, AppState.MODE_GRID, AppState.MODE_COVERS);


        p.getMenu().addCheckbox(getString(R.string.hide_read_books), AppState.get().isHideReadBook, new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                AppState.get().isHideReadBook = isChecked;
                TempHolder.listHash++;

                populate();
            }
        });

        for (int i = 0; i < names.size(); i++) {
            final int index = i;
            p.getMenu().add(names.get(i)).setIcon(icons.get(i)).setOnMenuItemClickListener(new OnMenuItemClickListener() {

                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    AppState.get().recentMode = actions.get(index);
                    onGridList.setImageResource(icons.get(index));
                    onGridList();
                    return false;
                }
            });
        }

        // Emptying the shelf is not something to leave a tap away in the bar, and it asks
        // before it does anything.
        p.getMenu().add(R.string.clear_all).setIcon(R.drawable.glyphicons_17_bin).setOnMenuItemClickListener(new OnMenuItemClickListener() {

            @Override
            public boolean onMenuItemClick(MenuItem item) {
                AlertDialogs.showDialog(getActivity(),
                                        getString(R.string.do_you_want_to_clear_everything_),
                                        getString(R.string.ok),
                                        clearAllRecent);
                return false;
            }
        });


        p.show();
    }



    @Override
    public void notifyFragment() {
        LOG.d("RecentFragment2","notifyFragment");
        populate();
    }

    @Override
    public void resetFragment() {
        LOG.d("RecentFragment2","resetFragment");
        onGridList();
        populate();
    }


    /**
     * The history reads like a diary: today on top, then each day under its own date.
     * Headers reuse the library's divider rows; the labels come from system-localised
     * strings and date formatting, so no new translations are needed.
     */
    private List<FileMeta> groupedByDay(List<FileMeta> items) {
        List<FileMeta> grouped = new ArrayList<>();
        if (items == null || items.isEmpty()) {
            return grouped;
        }
        Calendar now = Calendar.getInstance();
        int todayYear = now.get(Calendar.YEAR);
        int todayDay = now.get(Calendar.DAY_OF_YEAR);
        java.text.DateFormat fmt = android.text.format.DateFormat.getMediumDateFormat(getContext());
        Long lastKey = null;
        for (FileMeta meta : items) {
            Long t = meta == null ? null : meta.getIsRecentTime();
            long millis = resolveSafeDisplayTime(t, meta == null ? null : meta.getPath());
            if (millis <= 0L) {
                if (lastKey == null || lastKey != -1L) {
                    FileMeta header = new FileMeta();
                    header.setCusType(FileMetaAdapter.DISPALY_TYPE_LAYOUT_TITLE_DIVIDER);
                    header.setTitle(getString(R.string.vr_recently_added));
                    grouped.add(header);
                    lastKey = -1L;
                }
                grouped.add(meta);
                continue;
            }
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(millis);
            int day = c.get(Calendar.DAY_OF_YEAR);
            int year = c.get(Calendar.YEAR);
            long key = year * 366L + day;
            if (lastKey == null || lastKey != key) {
                FileMeta header = new FileMeta();
                header.setCusType(FileMetaAdapter.DISPALY_TYPE_LAYOUT_TITLE_DIVIDER);
                header.setTitle(year == todayYear && day == todayDay
                        ? getString(R.string.today)
                        : fmt.format(c.getTime()));
                grouped.add(header);
                lastKey = key;
            }
            grouped.add(meta);
        }
        return grouped;
    }

    /** Never lets epoch 0 render as 1970-01-01. Falls back to file mtime or 0 (Recently Added). */
    public static long resolveSafeDisplayTime(Long recentTime, String path) {
        if (recentTime != null && recentTime > 946684800000L) { // after 2000-01-01
            return recentTime;
        }
        if (path != null && !path.isEmpty()) {
            try {
                File f = new File(path);
                if (f.exists() && f.lastModified() > 946684800000L) {
                    return f.lastModified();
                }
            } catch (Throwable ignored) {
            }
        }
        return 0L;
    }

    /**
     * The date heads are set as editorial labels - small, spaced, tertiary - rather than as
     * the library's bold dividers. The base adapter draws them for every screen that uses
     * the divider row, so the change is made here for this list alone.
     */
    private class RecentFileMetaAdapter extends FileMetaAdapter {
        @Override
        public void onBindViewHolder(final RecyclerView.ViewHolder holder, final int position) {
            super.onBindViewHolder(holder, position);
            if (holder instanceof NameDividerViewHolder) {
                TextView label = ((NameDividerViewHolder) holder).title;
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                label.setAllCaps(true);
                label.setLetterSpacing(0.1f);
                label.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
                label.setTextColor(tertiaryColor());
                label.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                label.setPadding(Dips.dpToPx(4), Dips.dpToPx(16), Dips.dpToPx(4), Dips.dpToPx(6));
            }
        }
    }

}
