package com.foobnix.ui2.fragment;

import static com.foobnix.pdf.info.AppsConfig.SEARCH_FRAGMENT_WORKER_NAME;
import static com.foobnix.pdf.info.AppsConfig.WORKER_POLICY;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MenuItem.OnMenuItemClickListener;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.util.Pair;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.OnScrollListener;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.foobnix.LibreraApp;
import com.foobnix.android.utils.Apps;
import com.foobnix.android.utils.BaseItemLayoutAdapter;
import com.foobnix.android.utils.Dips;
import com.foobnix.android.utils.Keyboards;
import com.foobnix.android.utils.LOG;
import com.foobnix.android.utils.ResultResponse;
import com.foobnix.android.utils.StringDB;
import com.foobnix.android.utils.TxtUtils;
import com.foobnix.android.utils.Views;
import com.foobnix.dao2.FileMeta;
import com.foobnix.model.AppProfile;
import com.foobnix.model.AppState;
import com.foobnix.model.AppData;
import com.foobnix.model.Pinned;
import com.foobnix.pdf.info.Android6;
import com.foobnix.pdf.info.AppsConfig;
import com.foobnix.pdf.info.Clouds;
import com.foobnix.pdf.info.ExtUtils;
import com.foobnix.pdf.info.model.BookCSS;
import com.foobnix.pdf.info.IMG;
import com.foobnix.pdf.info.Prefs;
import android.util.TypedValue;
import com.foobnix.pdf.SlidingTabLayout;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.TintUtil;
import com.foobnix.pdf.info.view.EditTextHelper;
import com.foobnix.pdf.info.view.KeyCodeDialog;
import com.foobnix.pdf.info.view.MyPopupMenu;
import com.foobnix.pdf.info.widget.DialogTranslateFromTo;
import com.foobnix.pdf.info.wrapper.PopupHelper;
import com.foobnix.pdf.search.activity.msg.MessageSyncFinish;
import com.foobnix.pdf.search.activity.msg.NotifyAllFragments;
import com.foobnix.pdf.search.activity.msg.OpenTagMessage;
import com.foobnix.pdf.search.activity.msg.SearchMetaMsg;
import com.foobnix.sys.TempHolder;
import com.foobnix.ui2.AdsFragmentActivity;
import com.foobnix.ui2.AppDB;
import com.foobnix.ui2.AppDB.SEARCH_IN;
import com.foobnix.ui2.MainTabs2;
import com.foobnix.ui2.AppDB.SORT_BY;
import com.foobnix.ui2.BooksService;
import com.foobnix.ui2.adapter.AuthorsAdapter2;
import com.foobnix.ui2.adapter.FileMetaAdapter;
import com.foobnix.work.CheckDeletedBooksWorker;
import com.foobnix.work.SearchAllBooksWorker;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EmptyStackException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Stack;

public class SearchFragment2 extends UIFragment<FileMeta> {

    public static final String EMPTY_ID = "\u00A0";
    public static final Pair<Integer, Integer> PAIR =
            new Pair<Integer, Integer>(R.string.library, R.drawable.ic_vr_library);
    private static final String CMD_KEYCODE = "@@keycode_config";
    private static final String CMD_EDIT_AUTO_COMPLETE = "@@edit_autocomple";
    private static final String CMD_MARGIN = "@@keycode_margin";
    private static final String FORMAT_ALL = "ALL";
    /** The formats the shelf can be narrowed to. Proprietary names, so they are not translated. */
    private static final String[] FORMAT_FILTERS = {"EPUB", "PDF", "MOBI", "FB2", "CBZ"};

    public static int NONE = -1;
    public static List<FileMeta> cacheItems;
    final Set<String> autocomplitions = new HashSet<String>();
    public int prevLibModeAuthors = NONE;
    public int rememberPos = 0;
    FileMetaAdapter searchAdapter;
    AuthorsAdapter2 authorsAdapter;
    TextView countBooks, layoutErrorOnRestart;
    Handler handler;
    ImageView sortBy, sortOrder, myAutoCompleteImage, cleanFilter, menu2;
    View secondTopPanel, layoutError;
    View libraryChrome, filterLayout, filterScroll, librarySkeleton;
    LinearLayout filterChips;
    TextView libraryStatus, libraryDisplayTitle;
    /** The format chosen in the chip row; null while the row is on "all". */
    String selectedFormat;
    /** Every book the last query returned, before the chip row narrows what is shown. */
    final List<FileMeta> allItems = new ArrayList<FileMeta>();
    /**
     * Whether the library can be rebuilt right now. The screen used to read this off the
     * refresh button's own state; the button is gone - the panel's Update does the rebuild -
     * so the state is kept here.
     */
    boolean isLibraryReady = true;
    AutoCompleteTextView searchEditText;
    Runnable hideKeyboard = new Runnable() {

        @Override public void run() {
            Keyboards.close(searchEditText);
            Keyboards.hideNavigation(getActivity());
        }
    };
    Runnable saveAutoComplete = new Runnable() {

        @Override public void run() {
            String txt = searchEditText.getText()
                                       .toString()
                                       .trim();
            if (TxtUtils.isNotEmpty(txt) && !txt.startsWith("@@") && !StringDB.contains(AppState.get().myAutoCompleteDb,
                    txt)) {
                if (!searchAdapter.getItemsList()
                                  .isEmpty()) {
                    StringDB.add(AppState.get().myAutoCompleteDb, txt, (db) -> AppState.get().myAutoCompleteDb = db);
                    autocomplitions.add(txt);
                    updateFilterListAdapter();
                    myAutoCompleteImage.setVisibility(View.VISIBLE);
                }

            }

        }
    };
    BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {

        @Override public void onReceive(Context context, Intent intent) {

            if (BooksService.RESULT_SEARCH_FINISH.equals(intent.getStringExtra(Intent.EXTRA_TEXT))) {
                searchAndOrderAsync();
                setSearchHint(R.string.library);
                isLibraryReady = true;

                if (AppsConfig.IS_LOG) {
                    setSearchHint(Apps.getApplicationName(getContext()));
                }

            } else if (BooksService.RESULT_SEARCH_COUNT.equals(intent.getStringExtra(Intent.EXTRA_TEXT))) {
                int count = intent.getIntExtra("android.intent.extra.INDEX", 0);
                if (count > 0) {
                    countBooks.setText("" + count);
                }
                setSearchHint(R.string.searching_please_wait_);
                isLibraryReady = false;
            } else if (BooksService.RESULT_BUILD_LIBRARY.equals(intent.getStringExtra(Intent.EXTRA_TEXT))) {
                isLibraryReady = false;
                setSearchHint(R.string.extracting_information_from_books);
            } else if (BooksService.RESULT_SEARCH_MESSAGE_TXT.equals(intent.getStringExtra(Intent.EXTRA_TEXT))) {
                setSearchHint(intent.getStringExtra("TEXT"));
            } else if (BooksService.RESULT_NOTIFY_ALL.equals(intent.getStringExtra(Intent.EXTRA_TEXT))) {
                TempHolder.listHash++;
                EventBus.getDefault()
                        .post(new NotifyAllFragments());
            }
        }

    };
    Runnable sortAndSeach = new Runnable() {

        @Override public void run() {
            recyclerView.scrollToPosition(0);
            searchAndOrderAsync();
        }
    };
    private final TextWatcher filterTextWatcher = new TextWatcher() {

        @Override public void afterTextChanged(final Editable s) {
            AppState.get().searchQuery = s.toString();
        }

        @Override
        public void beforeTextChanged(final CharSequence s, final int start, final int count, final int after) {
        }

        @Override public void onTextChanged(final CharSequence s, final int start, final int before, final int count) {
            if (//
                    AppState.get().libraryMode == AppState.MODE_GRID || //
                            AppState.get().libraryMode == AppState.MODE_LIST || //
                            AppState.get().libraryMode == AppState.MODE_LIST_COMPACT || //
                            AppState.get().libraryMode == AppState.MODE_COVERS//
            ) {
                handler.removeCallbacks(sortAndSeach);
                handler.removeCallbacks(hideKeyboard);
                if (s.toString()
                     .trim()
                     .length() == 0) {
                    handler.postDelayed(sortAndSeach, 250);
                    handler.postDelayed(hideKeyboard, 2000);
                } else {
                    handler.postDelayed(sortAndSeach, 1000);
                }
            }
            myAutoCompleteImage.setVisibility(View.GONE);
            handler.removeCallbacks(saveAutoComplete);

            if (StringDB.contains(AppState.get().myAutoCompleteDb, s.toString()
                                                                    .trim())) {
                myAutoCompleteImage.setVisibility(View.VISIBLE);
            } else {
                handler.postDelayed(saveAutoComplete, 10000);
            }

        }

    };
    boolean isOnTop = false;
    private String NO_SERIES = ":no-series";
    private String NO_DATE = "---";
    private Stack<String> prevText = new Stack<String>();
    private ImageView onGridlList;
    ResultResponse<String> onAuthorSeriesClick = new ResultResponse<String>() {

        @Override public boolean onResultRecive(String result) {
            rememberPos = ((LinearLayoutManager) recyclerView.getLayoutManager()).findLastVisibleItemPosition();
            onMetaInfoClick(SEARCH_IN.getByMode(AppState.get().libraryMode), result);
            return false;
        }
    };
    ResultResponse<String> onAuthorClick = new ResultResponse<String>() {

        @Override public boolean onResultRecive(String result) {
            onMetaInfoClick(SEARCH_IN.AUTHOR, result);
            return false;
        }
    };
    ResultResponse<String> onSeriesClick = new ResultResponse<String>() {

        @Override public boolean onResultRecive(String result) {
            if (result.contains(NO_SERIES)) {
                onMetaInfoClick(SEARCH_IN.getByPrefix(searchEditText.getText()
                                                                    .toString()), result);
            } else {
                onMetaInfoClick(SEARCH_IN.SERIES, result);
            }
            return false;
        }
    };

    @Override public Pair<Integer, Integer> getNameAndIconRes() {
        return PAIR;
    }

    @Override public void onTintChanged() {
        if (isChromeOnPaper()) {
            styleLibraryOnPaper();
        } else {
            styleLibraryOnTint();
        }
    }

    /** Whether the header is the main screen's paper chrome, rather than a tint band in a dialog. */
    private boolean isChromeOnPaper() {
        return getActivity() instanceof MainTabs2;
    }

    /**
     * Paints the library's header as editorial chrome: warm paper with a hairline along its
     * foot, the marks on it in ink, and the shelf's name set in the serif as the page's one
     * display line. The page under it is the shelf, which the chrome is laid over.
     */
    private void styleLibraryOnPaper() {
        if (libraryChrome != null) {
            libraryChrome.setBackground(TintUtil.chromeBarBackground());
        }
        if (filterLayout != null) {
            filterLayout.setBackgroundColor(Color.TRANSPARENT);
        }
        if (secondTopPanel != null) {
            secondTopPanel.setBackgroundColor(Color.TRANSPARENT);
        }
        tintHeaderMarks();
        if (countBooks != null) {
            countBooks.setTextColor(TintUtil.chromeInkSecondary());
        }
        styleSearchFieldOnPaper();
        refreshFilterChips();
        refreshFilterChromeVisibility();
        styleLibraryStatus();
    }

    /** The library header in the dialog: the bar is the tint, and the marks on it are white. */
    private void styleLibraryOnTint() {
        if (secondTopPanel != null) {
            secondTopPanel.setBackgroundColor(Color.TRANSPARENT);
        }
        int colorTheme = TintUtil.getColorInDayNighth();
        colorTheme = ColorUtils.setAlphaComponent(colorTheme, 230);
        TintUtil.setUITextColor(countBooks, colorTheme);
        TintUtil.setTintImageNoAlpha(cleanFilter, colorTheme);
        TintUtil.setTintImageNoAlpha(myAutoCompleteImage, colorTheme);
        TintUtil.setTintImageNoAlpha(menu2, Color.WHITE);
        styleFilterLineOnTint();
        // The chip row and the count line are the shelf page's own; a dialog has no shelf.
        refreshFilterChromeVisibility();
    }

    /** Every mark on the header is drawn in the same ink as the shelf's name. */
    private void tintHeaderMarks() {
        int ink = TintUtil.chromeInk();
        setHeaderTint(menu2, ink);
        setHeaderTint(myAutoCompleteImage, ink);
        setHeaderTint(cleanFilter, ink);
        setHeaderTint(sortBy, ink);
        setHeaderTint(sortOrder, ink);
        setHeaderTint(onGridlList, ink);
        if (libraryChrome != null) {
            setHeaderTint(libraryChrome.findViewById(R.id.onUpdateLibrary), ink);
            setHeaderTint(libraryChrome.findViewById(R.id.settingsGear), ink);
        }
    }

    private void setHeaderTint(View view, int color) {
        if (view instanceof ImageView) {
            TintUtil.setTintImageNoAlpha((ImageView) view, color);
        }
    }

    /**
     * The field the shelf's name stands in: a warm well cut to the round of a pill, its words
     * in ink and its one display line set in the serif. On the paper chrome it needs no border
     * of its own - the well is the shape.
     */
    private void styleSearchFieldOnPaper() {
        if (libraryDisplayTitle != null) {
            TintUtil.setSerif(libraryDisplayTitle, true);
            libraryDisplayTitle.setTextColor(TintUtil.chromeInk());
        }
        if (searchEditText == null) {
            return;
        }
        boolean night = AppState.get().appTheme == AppState.THEME_DARK
                || AppState.get().appTheme == AppState.THEME_DARK_OLED;
        int well = ContextCompat.getColor(searchEditText.getContext(),
                night ? R.color.vr_night_card : R.color.vr_alabaster);
        GradientDrawable field = new GradientDrawable();
        field.setCornerRadius(Dips.dpToPx(999));
        field.setColor(well);
        field.setStroke(Math.max(1, Dips.DP_1), TintUtil.chromeHairline());
        searchEditText.setBackground(field);
        android.graphics.drawable.Drawable mag = ContextCompat.getDrawable(searchEditText.getContext(), R.drawable.ic_vr_search);
        if (mag != null) {
            mag = mag.mutate();
            int iconPx = Dips.dpToPx(16);
            mag.setBounds(0, 0, iconPx, iconPx);
            TintUtil.setDrawableTint(mag, TintUtil.chromeInkTertiary());
            searchEditText.setCompoundDrawables(mag, null, null, null);
            searchEditText.setCompoundDrawablePadding(Dips.dpToPx(8));
        }
        searchEditText.setPadding(Dips.dpToPx(14),
                                  Dips.dpToPx(6),
                                  searchEditText.getPaddingRight(),
                                  Dips.dpToPx(6));
        searchEditText.setTextColor(TintUtil.chromeInk());
        searchEditText.setHintTextColor(TintUtil.chromeInkTertiary());
        searchEditText.setTypeface(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL);
        searchEditText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
    }

    /** The chip row for the formats, built once in code so no new layout or string is added. */
    private void buildFilterChips() {
        if (filterChips == null) {
            return;
        }
        filterChips.removeAllViews();
        addFilterChip(FORMAT_ALL, null);
        for (String format : FORMAT_FILTERS) {
            addFilterChip(format, format);
        }
        refreshFilterChips();
        // The chrome grew by a row: the page re-measures so the list pulls up under all of it.
        if (getView() != null) {
            getView().requestLayout();
        }
    }

    private void addFilterChip(String label, final String format) {
        TextView chip = new TextView(getActivity());
        chip.setText(label);
        chip.setSingleLine(true);
        chip.setGravity(Gravity.CENTER);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        chip.setLetterSpacing(0.02f);
        int side = Dips.dpToPx(12);
        chip.setPadding(side, Dips.dpToPx(5), side, Dips.dpToPx(5));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = Dips.dpToPx(8);
        chip.setLayoutParams(lp);
        // "≡" alone would be read as nothing aloud; the word behind it is the shelf itself.
        chip.setContentDescription(format == null ? getString(R.string.books) : format);
        chip.setTag(format == null ? FORMAT_ALL : format);
        chip.setOnClickListener(v -> {
            String picked = (String) v.getTag();
            String next = FORMAT_ALL.equals(picked) ? null : picked;
            if (next == null ? selectedFormat == null : next.equals(selectedFormat)) {
                return;
            }
            selectedFormat = next;
            refreshFilterChips();
            applyFormatFilter();
        });
        filterChips.addView(chip);
    }

    /** Repaints the chips for the chosen format and the current theme: cinnabar and paper. */
    private void refreshFilterChips() {
        if (filterChips == null) {
            return;
        }
        int hairline = TintUtil.chromeHairline();
        for (int i = 0; i < filterChips.getChildCount(); i++) {
            View child = filterChips.getChildAt(i);
            if (!(child instanceof TextView)) {
                continue;
            }
            TextView chip = (TextView) child;
            String tag = (String) chip.getTag();
            boolean chosen = selectedFormat == null ? FORMAT_ALL.equals(tag)
                    : tag != null && tag.equals(selectedFormat);
            boolean night = AppState.get().appTheme == AppState.THEME_DARK
                    || AppState.get().appTheme == AppState.THEME_DARK_OLED;
            GradientDrawable pill = new GradientDrawable();
            pill.setCornerRadius(Dips.dpToPx(999));
            if (chosen) {
                // The design marks the chosen chip with sumi ink, not the accent: the accent
                // stays for the seal, the highlights and the progress.
                pill.setColor(TintUtil.chromeInk());
                chip.setTextColor(night ? Color.parseColor("#141413") : Color.WHITE);
            } else {
                pill.setColor(ContextCompat.getColor(chip.getContext(),
                        night ? R.color.vr_night_card : R.color.vr_card));
                pill.setStroke(Math.max(1, Dips.DP_1), hairline);
                chip.setTextColor(TintUtil.chromeInkSecondary());
            }
            chip.setBackground(pill);
        }
    }

    /**
     * Narrows the books already on the shelf to the chosen format. The query behind the list is
     * not run again: the format is a reading of the result the adapter already holds.
     */
    private void applyFormatFilter() {
        if (searchAdapter == null || searchEditText == null) {
            return;
        }
        List<FileMeta> shown = new ArrayList<FileMeta>();
        if (selectedFormat == null) {
            shown.addAll(allItems);
        } else {
            for (FileMeta meta : allItems) {
                if (isBookFile(meta) && selectedFormat.equalsIgnoreCase(bookFormat(meta))) {
                    shown.add(meta);
                }
            }
        }
        searchAdapter.clearItems();
        searchAdapter.getItemsList().addAll(shown);
        searchAdapter.notifyDataSetChanged();
        String txt = searchEditText.getText().toString().trim();
        // A format with no books is a miss, and the notice says so; the notice that asks for
        // folders is only for a shelf with no books at all.
        showEmptyState(shown.isEmpty(),
                       TxtUtils.isEmpty(txt) && selectedFormat != null ? selectedFormat : txt);
        showBookCount();
    }

    /** The extension a book is shelved under: the filter reads the field the card shows. */
    private static String bookFormat(FileMeta meta) {
        if (meta == null) {
            return null;
        }
        return meta.getChild() != null ? meta.getChild() : meta.getExt();
    }

    /** A book, as opposed to the headings that group books when the shelf is sorted by one. */
    private static boolean isBookFile(FileMeta meta) {
        return meta != null && meta.getCusType() == null;
    }

    private static boolean isFileLibraryMode() {
        int mode = AppState.get().libraryMode;
        return mode == AppState.MODE_GRID || mode == AppState.MODE_COVERS
                || mode == AppState.MODE_LIST || mode == AppState.MODE_LIST_COMPACT;
    }

    /** The chip row and the shelf's count line belong to the book shelf only, and only on paper. */
    private void refreshFilterChromeVisibility() {
        boolean shelf = isChromeOnPaper() && isFileLibraryMode();
        if (filterScroll != null) {
            filterScroll.setVisibility(shelf ? View.VISIBLE : View.GONE);
        }
        if (libraryStatus != null && !shelf) {
            libraryStatus.setVisibility(View.GONE);
        }
    }

    /**
     * The shelf's one data line: how many books are on it. The rest of the design's line -
     * "100% LOCAL · 0 ADS" - has no existing string behind it, so it is left out rather than
     * written in English into a translated page.
     */
    private void showLibraryStatus(int count) {
        if (libraryStatus == null) {
            return;
        }
        boolean show = count > 0 && isChromeOnPaper() && isFileLibraryMode();
        if (!show) {
            libraryStatus.setVisibility(View.GONE);
            return;
        }
        // The claim is the design's own English colophon line; the count is localised.
        libraryStatus.setText(count + " " + getString(R.string.number_of_books)
                                       + "  \u00B7  100% LOCAL  \u00B7  0 ADS");
        libraryStatus.setVisibility(View.VISIBLE);
        if (getView() != null) {
            getView().requestLayout();
        }
    }

    /** The count's paper pill: the paper under a hairline ring, nothing filled. */
    private void styleLibraryStatus() {
        if (libraryStatus == null) {
            return;
        }
        boolean night = AppState.get().appTheme == AppState.THEME_DARK
                || AppState.get().appTheme == AppState.THEME_DARK_OLED;
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(Dips.dpToPx(10));
        pill.setColor(ContextCompat.getColor(libraryStatus.getContext(),
                night ? R.color.vr_night_card : R.color.vr_card));
        pill.setStroke(Math.max(1, Dips.DP_1), TintUtil.chromeHairline());
        libraryStatus.setBackground(pill);
        libraryStatus.setTextColor(TintUtil.chromeInkSecondary());
    }

    /**
     * The field's prompt is set from a dozen places - the shelf's own name, what is still
     * loading, what went wrong. It is drawn as it is now: the name is the page's display line,
     * set in the serif, and shouting a sentence in capitals above the books does not suit it.
     */
    private void setSearchHint(int resId) {
        setSearchHint(getString(resId));
    }

    private void setSearchHint(CharSequence hint) {
        searchEditText.setHint(hint);
    }

    /**
     * The filter line stands on the tint band the header is painted in, not on the page, so
     * it is drawn to be read against it: the menu the same white as the buttons on the far
     * side, and the field a rounded well with its words in white, rather than a boxed-out
     * rectangle with a border cutting it from the colour it sits on.
     */
    private void styleFilterLineOnTint() {
        if (getId() != R.id.pager) {
            return;
        }
        menu2.setBackgroundResource(R.drawable.bg_round_press);
        TintUtil.setTintImageNoAlpha(menu2, Color.WHITE);

        // The buttons stand on the bar itself. Their own panel was a second, solid block of
        // the same tint laid over a bar the page shows through - a darker patch with an
        // edge of its own, right where the bar was meant to read as one surface.
        secondTopPanel.setBackgroundColor(Color.TRANSPARENT);

        searchEditText.setBackgroundResource(R.drawable.bg_search_round);
        searchEditText.setPadding(Dips.DP_15,
                                  searchEditText.getPaddingTop(),
                                  searchEditText.getPaddingRight(),
                                  searchEditText.getPaddingBottom());
        TintUtil.setUITextColor(searchEditText, Color.WHITE);
        countBooks.setTextColor(Color.WHITE);
        TintUtil.setTintImageNoAlpha(cleanFilter, Color.WHITE);
        TintUtil.setTintImageNoAlpha(myAutoCompleteImage, Color.WHITE);
    }

    public void onGridList() {
        onGridList(AppState.get().libraryMode, onGridlList, searchAdapter, authorsAdapter);
        // The view menu puts a new mark on its button; on the paper header it has to be drawn in
        // the same ink as the rest of the chrome after every change.
        if (isChromeOnPaper()) {
            tintHeaderMarks();
        }
    }

    public void initAutocomplition() {
        autocomplitions.clear();
        for (SEARCH_IN search : AppDB.SEARCH_IN.values()) {
            if (search == SEARCH_IN.SERIES) {
                autocomplitions.add(search.getDotPrefix() + " *");
            } else {
                autocomplitions.add(search.getDotPrefix());
            }
        }

        autocomplitions.add(CMD_KEYCODE);
        autocomplitions.add(CMD_MARGIN);
        autocomplitions.add(CMD_EDIT_AUTO_COMPLETE);

        autocomplitions.addAll(StringDB.asList(AppState.get().myAutoCompleteDb));

        updateFilterListAdapter();
    }

    public void updateFilterListAdapter() {
        try {
            ArrayList<String> list = new ArrayList<String>(autocomplitions);
            Collections.sort(list);
            ArrayAdapter<String> adapter =
                    new ArrayAdapter<String>(getActivity(), android.R.layout.simple_spinner_dropdown_item, list);
            searchEditText.setAdapter(adapter);
            searchEditText.setThreshold(1);
        } catch (Exception e) {
            LOG.e(e);
        }

    }

    @Override public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search2, container, false);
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

//        String greet = (String) (Object) new Greeting().greet();
//        Toast.makeText(getActivity(), greet,Toast.LENGTH_LONG).show();

        LOG.d("Context-SF-getContext", getContext());
        LOG.d("Context-SF-getApplicationContext", getActivity().getApplicationContext());
        LOG.d("Context-SF-getBaseContext", getActivity().getBaseContext());
        LOG.d("Context-SF-LibreraApp.context", LibreraApp.context);

        LOG.d("SearchFragment2 onCreateView");

        NO_SERIES = " (" + getString(R.string.without_series) + ")";
        NO_DATE = getString(R.string.no_date);

        handler = new Handler(Looper.getMainLooper());

        secondTopPanel = view.findViewById(R.id.secondTopPanel);
        countBooks = (TextView) view.findViewById(R.id.countBooks);
        isLibraryReady = true;
        cleanFilter = (ImageView) view.findViewById(R.id.cleanFilter);
        sortBy = (ImageView) view.findViewById(R.id.sortBy);
        sortOrder = (ImageView) view.findViewById(R.id.sortOrder);
        menu2 = (ImageView) view.findViewById(R.id.menu2);
        myAutoCompleteImage = (ImageView) view.findViewById(R.id.myAutoCompleteImage);
        searchEditText = (AutoCompleteTextView) view.findViewById(R.id.filterLine);
        recyclerView = (RecyclerView) view.findViewById(R.id.recyclerView);

        libraryChrome = view.findViewById(R.id.libraryChrome);
        libraryDisplayTitle = (TextView) view.findViewById(R.id.libraryDisplayTitle);
        librarySkeleton = view.findViewById(R.id.librarySkeleton);
        filterLayout = view.findViewById(R.id.filterLayout);
        filterScroll = view.findViewById(R.id.filterScroll);
        filterChips = (LinearLayout) view.findViewById(R.id.filterChips);
        libraryStatus = (TextView) view.findViewById(R.id.libraryStatus);
        if (librarySkeleton != null) {
            librarySkeleton.setVisibility(View.VISIBLE);
            handler.postDelayed(() -> {
                if (librarySkeleton != null) {
                    librarySkeleton.setVisibility(View.GONE);
                }
            }, 2500);
        }
        buildFilterChips();

        bindOnGrantPanel(view.findViewById(R.id.layoutOnGrant));

        layoutError = view.findViewById(R.id.layoutError);
        layoutErrorOnRestart = view.findViewById(R.id.layoutErrorOnRestart);
        layoutError.setVisibility(View.GONE);

        layoutError.setOnClickListener(new OnClickListener() {
            @Override public void onClick(View v) {
                rebuildLibrary();
            }
        });

        if (AppState.get().appTheme == AppState.THEME_DARK_OLED || (AppState.get().appTheme == AppState.THEME_DARK && TintUtil.color == Color.BLACK)) {
            searchEditText.setBackgroundResource(R.drawable.bg_search_edit_night);
        }

        myAutoCompleteImage.setVisibility(View.GONE);

        searchEditText.addTextChangedListener(filterTextWatcher);
        searchEditText.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        EditTextHelper.enableKeyboardSearch(searchEditText, new Runnable() {

            @Override public void run() {
                Keyboards.close(searchEditText);
                Keyboards.hideNavigation(getActivity());
            }
        });

        searchAdapter = new FileMetaAdapter();

        authorsAdapter = new AuthorsAdapter2();

        onGridlList = (ImageView) view.findViewById(R.id.onGridList);
        onGridlList.setOnClickListener(new OnClickListener() {

            @Override public void onClick(View v) {
                popupMenu(onGridlList);
            }
        });

        cleanFilter.setOnClickListener(new OnClickListener() {

            @Override public void onClick(View v) {
                searchEditText.setText("");
                recyclerView.scrollToPosition(0);
                searchAndOrderAsync();
            }
        });

        view.findViewById(R.id.onUpdateLibrary).setOnClickListener(v -> {
            if (getActivity() instanceof MainTabs2) {
                ((MainTabs2) getActivity()).showLibraryFolders();
            }
        });

        // The empty shelf points the way to the books: the same folders panel the
        // library header opens.
        view.findViewById(R.id.emptyAddFolder).setOnClickListener(v -> {
            if (getActivity() instanceof MainTabs2) {
                ((MainTabs2) getActivity()).showLibraryFolders();
            }
        });

        sortBy.setOnClickListener(new OnClickListener() {

            @Override public void onClick(View v) {
                sortByPopup(v);
            }
        });

        // The sort button says which way round the list runs; a long press turns it round.
        sortBy.setOnLongClickListener(new OnLongClickListener() {

            @Override public boolean onLongClick(View v) {
                AppState.get().isSortAsc = !AppState.get().isSortAsc;
                recyclerView.scrollToPosition(0);
                searchAndOrderAsync();
                return true;
            }
        });
        sortOrder.setVisibility(View.GONE);

        bindAdapter(searchAdapter);

        searchAdapter.setOnAuthorClickListener(onAuthorClick);
        searchAdapter.setOnSeriesClickListener(onSeriesClick);

        authorsAdapter.setOnItemClickListener(onAuthorSeriesClick);

        if (AppState.get().isRestoreSearchQuery && !TxtUtils.isEmpty(AppState.get().searchQuery)) {
            searchEditText.setText(AppState.get().searchQuery);
        }

        onGridList();

        boolean errorExist = Prefs.get()
                                  .isErrorExist(AppProfile.getCurrent(), 0);

        layoutError.setVisibility(errorExist ? View.VISIBLE : View.GONE);
        if (BooksService.isRunning) {
            layoutError.setVisibility(View.GONE);
        }

        if (errorExist) {
            searchAndOrderAsync();
        } else {
            long count = AppProfile.bookCount;
            LOG.d("worker-starts", "cound-db", count);
            if (count == 0) {
                seachAll();
            } else {
                checkForDeleteBooks();
                searchAndOrderAsync();
            }
        }

        initAutocomplition();
        onTintChanged();

        recyclerView.addOnScrollListener(new OnScrollListener() {
            @Override public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
            }
        });

        myAutoCompleteImage.setOnClickListener(new OnClickListener() {

            @Override public void onClick(View v) {
                showAutoCompleteDialog();
            }
        });

        menu2.setOnClickListener(new OnClickListener() {
            @Override public void onClick(View view) {
                if (view.getRootView()
                        .findViewById(R.id.imageMenu1) != null) {
                    view.getRootView()
                        .findViewById(R.id.imageMenu1)
                        .performClick();
                }
            }
        });

        LocalBroadcastManager.getInstance(getActivity())
                             .registerReceiver(broadcastReceiver, new IntentFilter(BooksService.INTENT_NAME));

        return view;

    }

    @Subscribe(threadMode = ThreadMode.MAIN) public void showResult(MessageSyncFinish event) {
        // An empty library is normal now, and the empty state explains itself: the
        // "search was not complete" banner used to appear every time a scan came back
        // with zero books, accusing a reader with no books of having broken folders.
        layoutError.setVisibility(View.GONE);
    }

    public void showAutoCompleteDialog() {

        final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(R.string.search_history_and_autocomplete);

        final ListView list = new ListView(getActivity());

        final List<String> items = new ArrayList<String>(StringDB.asList(AppState.get().myAutoCompleteDb));
        Collections.sort(items);
        BaseItemLayoutAdapter<String> adapter =
                new BaseItemLayoutAdapter<String>(getActivity(), R.layout.path_item, items) {
                    @Override public void populateView(View layout, int position, final String item) {
                        TextView text = layout.findViewById(R.id.browserPath);
                        ImageView delete = layout.findViewById(R.id.delete);

                        text.setText(item);

                        delete.setOnClickListener(new OnClickListener() {

                            @Override public void onClick(View v) {
                                autocomplitions.remove(item);
                                items.remove(item);

                                StringDB.delete(AppState.get().myAutoCompleteDb, item,
                                        (db) -> AppState.get().myAutoCompleteDb = db);
                                notifyDataSetChanged();
                            }
                        });
                        layout.setOnClickListener(new OnClickListener() {

                            @Override public void onClick(View v) {
                                searchEditText.setText(item);
                                searchAndOrderAsync();
                            }
                        });

                    }
                };

        list.setAdapter(adapter);

        builder.setView(list);

        builder.setPositiveButton(R.string.close, new AlertDialog.OnClickListener() {

            @Override public void onClick(DialogInterface dialog, int which) {
            }
        });

        AlertDialog create = builder.create();
        create.setOnDismissListener(new OnDismissListener() {

            @Override public void onDismiss(DialogInterface dialog) {
                Keyboards.hideNavigation(getActivity());
            }
        });
        create.show();

        Keyboards.close(getActivity());

    }

    /**
     * The library also stands in a dialog over the reader, which is handed an empty bundle to
     * say so. There the notice is left out: the dialog is not where a clear install is set up.
     */
    @Override protected boolean isOnGrantPanelAllowed() {
        return getArguments() != Bundle.EMPTY;
    }

    @Override public void onResume() {
        updateContinueCard();
        super.onResume();
        // The bar carries one settings/menu entry now: the gear at its end.
        menu2.setVisibility(View.GONE);
    }

    @Override public void onStop() {
        super.onStop();
    }

    @Subscribe
    public void onMetaClick(SearchMetaMsg msg){
        onMetaInfoClick(msg.mode, msg.text);
    }

    private void onMetaInfoClick(SEARCH_IN mode, String result) {
        if (mode == SEARCH_IN.SERIES && !result.startsWith(EMPTY_ID)) {
            result = StringDB.EXACTMATCHCHAR + result + StringDB.EXACTMATCHCHAR;
        }

        searchEditText.setText(mode.getDotPrefix() + " " + result);
        AppState.get().libraryMode = AppState.get().previousLibraryMode;
        onGridList();
        searchAndOrderAsync();
    }

    private void seachAll() {
        try {
            LOG.d("SeachFragment2", "seachAll");
            searchAdapter.clearItems();
            searchAdapter.notifyDataSetChanged();
            IMG.clearMemoryCache();
            IMG.clearDiscCache();
            //BooksService.startForeground(getActivity(), BooksService.ACTION_SEARCH_ALL);

            SearchAllBooksWorker.run(getActivity());

        } catch (Exception e) {
            LOG.e(e);
        }
    }

    public void checkForDeleteBooks() {
        try {
            if (!AppState.get().isScanOnLaunch) {
                LOG.d("checkForDeleteBooks", "skip");
                return;
            }
            LOG.d("checkForDeleteBooks", "run");
            //BooksService.startForeground(getActivity(), BooksService.ACTION_REMOVE_DELETED);
            OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(CheckDeletedBooksWorker.class).build();
            WorkManager.getInstance(getContext())
                       .enqueueUniqueWork(SEARCH_FRAGMENT_WORKER_NAME, WORKER_POLICY, workRequest);
            //LOG.d("MessageWorker-Status checkForDeleteBooks");
        } catch (Exception e) {
            LOG.e(e);
        }
    }

    @Override public void onTextRecive(String txt) {
        searchAndOrderExteral(txt);
    }

    public void searchAndOrderExteral(String text) {
        if (searchEditText != null) {
            searchEditText.setText(text);
            searchAndOrderAsync();
        }

    }

    public void searchAndOrderAsync() {
        LOG.d("SeachFragment2", "searchAndOrderAsync");

        if (Apps.isDestroyedActivity(getActivity())) {
            return;
        }
        setSearchHint(R.string.msg_loading);
        sortBy.setImageResource(PopupHelper.sortIcon(AppState.get().isSortAsc));

        String order = getString(AppState.get().isSortAsc ? R.string.ascending : R.string.descending);
        // The mark alone says what it opens, so the field being sorted on is left to it.
        sortBy.setContentDescription(getString(R.string.cd_sort_results) + " " + getString(
                AppDB.SORT_BY.getByID(AppState.get().sortBy).getResName()) + ", " + order);

        populate();

    }

    @Subscribe public void onShowTag(OpenTagMessage msg) {
        if (searchEditText != null) {
            searchEditText.setText("@tags " + msg.getTagName());
        }
        searchAndOrderAsync();

    }

    @Override public List<FileMeta> prepareDataInBackground() {
        LOG.d("SeachFragment2", "prepareDataInBackground");
        String txt = searchEditText.getText()
                                   .toString()
                                   .trim();
        if (Arrays.asList(AppState.MODE_GRID, AppState.MODE_COVERS, AppState.MODE_LIST, AppState.MODE_LIST_COMPACT)
                  .contains(AppState.get().libraryMode)) {

            if (!prevText.contains(txt)) {
                prevText.push(txt);
            }
            if (TxtUtils.isEmpty(txt)) {
                prevText.clear();
            }

            boolean isSearchOnlyEmpy = txt.contains(NO_SERIES);
            if (isSearchOnlyEmpy) {
                txt = txt.replace(NO_SERIES, "");
            }

            List<FileMeta> searchBy = AppDB.get()
                                           .searchBy(txt, SORT_BY.getByID(AppState.get().sortBy),
                                                   AppState.get().isSortAsc);

            ExtUtils.removeReadBooks(searchBy);
            ExtUtils.removeNotFound(searchBy);
            // Pinned books float, everything else keeps the order the reader asked for.
            Pinned.partition(getActivity(), searchBy);

            List<String> result = new ArrayList<String>();
            boolean byGenre = txt.startsWith(SEARCH_IN.GENRE.getDotPrefix());
            boolean byAuthor = txt.startsWith(SEARCH_IN.AUTHOR.getDotPrefix());
            if (!txt.contains("::") && (byGenre || byAuthor)) {
                if (isSearchOnlyEmpy) {
                    Iterator<FileMeta> iterator = searchBy.iterator();
                    while (iterator.hasNext()) {
                        if (TxtUtils.isNotEmpty(iterator.next()
                                                        .getSequence())) {
                            iterator.remove();
                        }
                    }
                    return searchBy;
                }

                boolean hasEmpySeries = false;
                for (FileMeta it : searchBy) {
                    String sequence = it.getSequence();
                    TxtUtils.addFilteredGenreSeries(sequence, result, true);
                    if (!hasEmpySeries && TxtUtils.isEmpty(sequence)) {
                        hasEmpySeries = true;
                    }
                }

                Collections.sort(result, String.CASE_INSENSITIVE_ORDER);
                Collections.reverse(result);

                String genreName = txt.replace(byGenre ? "@genre " : "@author ", "");
                for (String it : result) {
                    FileMeta fm = new FileMeta();
                    fm.setCusType(FileMetaAdapter.DISPALY_TYPE_SERIES);
                    fm.setSequence(it);
                    searchBy.add(0, fm);
                }
                if (hasEmpySeries && !result.isEmpty()) {
                    FileMeta fm = new FileMeta();
                    fm.setCusType(FileMetaAdapter.DISPALY_TYPE_SERIES);
                    fm.setSequence(genreName + NO_SERIES);
                    searchBy.add(result.size(), fm);
                }
            }

            if (//
                    AppState.get().sortBy == SORT_BY.PATH.getIndex() ||//
                            AppState.get().sortBy == SORT_BY.LANGUAGE.getIndex() ||//
                            AppState.get().sortBy == SORT_BY.PUBLICATION_YEAR.getIndex() || AppState.get().sortBy == SORT_BY.SERIES.getIndex() || AppState.get().sortBy == SORT_BY.PUBLISHER.getIndex()) {//

                List<FileMeta> res = new ArrayList<FileMeta>();
                String last = null;

                String extDir = Environment.getExternalStorageDirectory()
                                           .getPath();

                int count = 0;
                FileMeta fm = null;

                ///

                for (FileMeta it : searchBy) {
                    String parentName = "";
                    if (AppState.get().sortBy == SORT_BY.PUBLISHER.getIndex()) {
                        parentName = "" + it.getPublisher();
                    } else if (AppState.get().sortBy == SORT_BY.SERIES.getIndex()) {
                        parentName = "" + TxtUtils.nullToEmpty(it.getSequence());
                        parentName = parentName.replace(",", "");
                        if (parentName.isEmpty()) {
                            parentName = "---";
                        }
                    } else if (AppState.get().sortBy == SORT_BY.PUBLICATION_YEAR.getIndex()) {
                        parentName = it.getYear() == null ? NO_DATE : "" + it.getYear();
                    } else if (AppState.get().sortBy == SORT_BY.PATH.getIndex()) {
                        parentName = it.getParentPath();
                        if (parentName != null) {
                            parentName = parentName.replace(extDir, "");
                        }
                    } else if (AppState.get().sortBy == SORT_BY.LANGUAGE.getIndex()) {
                        String lang = it.getLang();
                        if (TxtUtils.isEmpty(lang)) {
                            parentName = "---";
                        } else {
                            parentName = DialogTranslateFromTo.getLanuageByCode(lang);
                        }
                    }
                    count++;
                    if (parentName != null && !parentName.equals(last)) {
                        if (fm != null) {
                            fm.setTitle(fm.getTitle() + " (" + count + ")");
                        }
                        fm = new FileMeta();
                        fm.setCusType(FileMetaAdapter.DISPALY_TYPE_LAYOUT_TITLE_DIVIDER);
                        fm.setTitle(parentName);
                        count = 0;
                        last = parentName;
                        res.add(fm);
                    }
                    res.add(it);
                }
                if (fm != null) {
                    fm.setTitle(fm.getTitle() + " (" + (count + 1) + ")");
                }
                searchBy = res;
            }

            return searchBy;
        } else {
            return null;
        }
    }

    public void toastState(String command, boolean state) {
        Toast.makeText(getContext(), command + " [" + (state ? "ON" : "OFF") + "]", Toast.LENGTH_LONG)
             .show();
    }

    @Override public void populateDataInUI(List<FileMeta> items) {
        cacheItems = items;
        handler.removeCallbacks(sortAndSeach);

        String txt = searchEditText.getText()
                                   .toString()
                                   .trim();
        setSearchHint(R.string.library);

        //if(AppsConfig.IS_LOG){
        //setSearchHint(Apps.getApplicationName(getContext()));
        //}

        if (CMD_KEYCODE.equals(txt)) {
            new KeyCodeDialog(getActivity(), null);
            searchEditText.setText("");
        }
        if (CMD_MARGIN.equals(txt)) {
            SwipeRefreshLayout layout = getActivity().findViewById(R.id.swipeRefreshLayout);
            final FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) layout.getLayoutParams();
            layoutParams.rightMargin = Dips.screenWidth() / 4;
            layout.setLayoutParams(layoutParams);
            searchEditText.setText("");
        }

        if (CMD_EDIT_AUTO_COMPLETE.equals(txt)) {
            searchEditText.setText("");
            showAutoCompleteDialog();
        }

        if (TxtUtils.isEmpty(txt)) {
            cleanFilter.setVisibility(View.GONE);
        } else {
            cleanFilter.setVisibility(View.VISIBLE);
        }

        if (Arrays.asList(AppState.MODE_GRID, AppState.MODE_COVERS, AppState.MODE_LIST, AppState.MODE_LIST_COMPACT)
                  .contains(AppState.get().libraryMode)) {
            AppState.get().previousLibraryMode = AppState.get().libraryMode;
            searchEditText.setEnabled(true);
            sortBy.setEnabled(true);
            sortBy.setVisibility(View.VISIBLE);

            allItems.clear();
            if (items != null) {
                allItems.addAll(items);
            }
            // The chip row is a reading of this result, not a second query: the books are kept
            // whole and the filter only narrows what the adapter shows.
            applyFormatFilter();
            updateContinueCard();
            handler.postDelayed(new Runnable() {

                @Override public void run() {
                    searchAdapter.notifyDataSetChanged();

                }
            }, 1000);

            // recyclerView.scrollToPosition(0);

        } else {
            prevLibModeAuthors = AppState.get().libraryMode;
            searchEditText.setEnabled(false);
            sortBy.setEnabled(false);
            sortBy.setVisibility(View.INVISIBLE);

            String empty = "";
            if (AppState.get().libraryMode == AppState.MODE_AUTHORS) {
                setSearchHint(R.string.author);
                empty = EMPTY_ID + getString(R.string.no_author);
            } else if (AppState.get().libraryMode == AppState.MODE_SERIES) {
                setSearchHint(R.string.serie);
                empty = EMPTY_ID + getString(R.string.no_serie);
            } else if (AppState.get().libraryMode == AppState.MODE_GENRE) {
                setSearchHint(R.string.genre);
                empty = EMPTY_ID + getString(R.string.no_genre);
            } else if (AppState.get().libraryMode == AppState.MODE_KEYWORDS) {
                setSearchHint(R.string.keywords);
                empty = EMPTY_ID + getString(R.string.no_keywords);
            } else if (AppState.get().libraryMode == AppState.MODE_USER_TAGS) {
                setSearchHint(R.string.my_tags);
                empty = EMPTY_ID + getActivity().getString(R.string.no_tag);
            } else if (AppState.get().libraryMode == AppState.MODE_LANGUAGES) {
                setSearchHint(R.string.language);
                empty = EMPTY_ID + getActivity().getString(R.string.no_language);
            } else if (AppState.get().libraryMode == AppState.MODE_PUBLICATION_DATE) {
                setSearchHint(R.string.publication_date);
                empty = EMPTY_ID + getActivity().getString(R.string.no_date);
            } else if (AppState.get().libraryMode == AppState.MODE_PUBLISHER) {
                setSearchHint(R.string.publisher);
                empty = EMPTY_ID + getActivity().getString(R.string.empy);
            }

            authorsAdapter.clearItems();
            List<String> list = AppDB.get()
                                     .getAll(SEARCH_IN.getByMode(AppState.get().libraryMode));
            if (AppState.get().libraryMode == AppState.MODE_LANGUAGES) {
                List<String> res = new ArrayList<String>();
                String prev = null;
                for (String ln : list) {
                    if (TxtUtils.isEmpty(ln)) {
                        ln = "";
                    } else if (ln.length() > 2) {
                        ln = ln.substring(0, 2);
                    }

                    String full = DialogTranslateFromTo.getLanuageByCode(ln);
                    String lnLow = ln.toLowerCase(Locale.US);

                    if (!lnLow.equals(prev)) {
                        prev = lnLow;
                        res.add(full + " (" + lnLow + ")");
                    }
                }
                list = res;

            }
            if (AppState.get().libraryMode == AppState.MODE_PUBLICATION_DATE) {
                Collections.reverse(list);
            }

            list.add(0, empty);
            authorsAdapter.getItemsList()
                          .addAll(list);
            authorsAdapter.notifyDataSetChanged();

            recyclerView.scrollToPosition(rememberPos);

        }

        if (librarySkeleton != null) {
            librarySkeleton.setVisibility(View.GONE);
        }
        refreshFilterChromeVisibility();
        showBookCount();

    }

    private void sortByPopup(final View view) {

        MyPopupMenu popup = new MyPopupMenu(getActivity(), view);
        PopupHelper.addSortOrder(popup, AppState.get().isSortAsc, () -> {
            AppState.get().isSortAsc = !AppState.get().isSortAsc;
            recyclerView.scrollToPosition(0);
            searchAndOrderAsync();
        });
        for (final SORT_BY sortBy : SORT_BY.values()) {
            popup.getMenu()
                 .add(sortBy.getResName())
                 .setIconSmall(AppState.get().sortBy == sortBy.getIndex() ? TintUtil.SORT_CURRENT_ICON : 0)
                 .setOnMenuItemClickListener(new OnMenuItemClickListener() {

                     @Override public boolean onMenuItemClick(MenuItem item) {
                         AppState.get().sortBy = sortBy.getIndex();
                         searchAndOrderAsync();
                         return false;
                     }
                 });
        }
        popup.show();
    }

    public void popupMenuTest() {
        popupMenu(onGridlList);
    }

    private void popupMenu(final ImageView onGridList) {
        MyPopupMenu p = new MyPopupMenu(getActivity(), onGridList);
        PopupHelper.addPROIcon(p, getActivity());
        List<Integer> names = Arrays.asList(R.string.list, //
                R.string.compact, //
                R.string.grid, //
                R.string.cover, //
                R.string.author, //
                R.string.genre, //
                R.string.serie, //
                R.string.keywords, //
                R.string.language, //
                R.string.my_tags, R.string.publisher, R.string.publication_date//
                                           );

        final List<Integer> icons = Arrays.asList(R.drawable.my_glyphicons_114_paragraph_justify, //
                R.drawable.my_glyphicons_114_justify_compact, //
                R.drawable.glyphicons_157_thumbnails, //
                R.drawable.glyphicons_158_thumbnails_small, //
                R.drawable.glyphicons_4_user, //
                R.drawable.glyphicons_66_tag, //
                R.drawable.glyphicons_115_list, //
                R.drawable.glyphicons_67_tags, //
                R.drawable.glyphicons_417_globe, //
                R.drawable.glyphicons_67_tags, R.drawable.glyphicons_451_hand_like,
                R.drawable.ic_vr_library);
        final List<Integer> actions = Arrays.asList(AppState.MODE_LIST, AppState.MODE_LIST_COMPACT, //
                AppState.MODE_GRID, //
                AppState.MODE_COVERS, //
                AppState.MODE_AUTHORS, //
                AppState.MODE_GENRE, //
                AppState.MODE_SERIES, //
                AppState.MODE_KEYWORDS, //
                AppState.MODE_LANGUAGES, //
                AppState.MODE_USER_TAGS, AppState.MODE_PUBLISHER, AppState.MODE_PUBLICATION_DATE); //

        for (int i = 0; i < names.size(); i++) {
            final int index = i;
            p.getMenu()
             .add(names.get(i))
             .setIcon(icons.get(i))
             .setOnMenuItemClickListener(new OnMenuItemClickListener() {

                 @Override public boolean onMenuItemClick(MenuItem item) {
                     AppState.get().libraryMode = actions.get(index);
                     onGridList.setImageResource(icons.get(index));
                     onGridList.setContentDescription(
                             getString(R.string.cd_view_menu) + " " + getString(names.get(index)));

                     if (Arrays.asList(AppState.MODE_PUBLICATION_DATE, AppState.MODE_PUBLISHER, AppState.MODE_AUTHORS,
                                       AppState.MODE_SERIES, AppState.MODE_GENRE, AppState.MODE_USER_TAGS, AppState.MODE_KEYWORDS,
                                       AppState.MODE_LANGUAGES)
                               .contains(AppState.get().libraryMode)) {
                         searchEditText.setText("");
                     }

                     onGridList();
                     searchAndOrderAsync();
                     return false;
                 }
             });
        }

        p.show();
        return;

    }

    @Override public void onDoubleClick() {
        if (isOnTop) {
            recyclerView.scrollToPosition(rememberPos);
        } else {
            rememberPos =
                    ((LinearLayoutManager) recyclerView.getLayoutManager()).findLastCompletelyVisibleItemPosition();
            recyclerView.scrollToPosition(0);
        }
        isOnTop = !isOnTop;
    }

    /** How many books the shelf shows under its name; the chip row can make that fewer. */
    public void showBookCount() {
        int count = 0;
        if (isFileLibraryMode() && searchAdapter != null) {
            for (FileMeta meta : searchAdapter.getItemsList()) {
                if (isBookFile(meta)) {
                    count++;
                }
            }
        } else if (recyclerView != null && recyclerView.getAdapter() != null) {
            // The author and tag pages list words, not books; there the count is their number.
            count = recyclerView.getAdapter().getItemCount();
        }
        countBooks.setText("" + count);
        showLibraryStatus(count);
    }

    @Override public boolean isBackPressed() {
        if (recyclerView == null) {
            return false;
        }
        if (recyclerView.getAdapter() instanceof FileMetaAdapter) {
            String searchText = searchEditText.getText()
                                              .toString();
            if (TxtUtils.isEmpty(searchText)) {
                return false;
            }

            if (searchText.startsWith("@")) {
                try {
                    prevText.pop();

                    String pop = prevText.pop();
                    LOG.d("pop", pop);
                    if (TxtUtils.isNotEmpty(pop)) {
                        searchEditText.setText(pop);
                        searchAndOrderAsync();
                        return true;
                    }

                } catch (EmptyStackException e) {
                    LOG.e(e);
                }
            }

            searchEditText.setText("");
            if (prevLibModeAuthors == NONE) {
                prevLibModeAuthors = AppState.get().previousLibraryMode;
            }
            AppState.get().libraryMode = prevLibModeAuthors;
            onGridList();
            searchAndOrderAsync();
            return true;

        } else {
            AppState.get().libraryMode = AppState.get().previousLibraryMode;
            onGridList();
            searchAndOrderAsync();
            return true;
        }
    }

    /**
     * Rebuilds the library from the folders listed in the preferences panel, without asking
     * for them again. The library screen has no button of its own for this any more - the
     * panel's Update does it - but the error line still offers it when a scan left nothing
     * to show.
     */
    private void rebuildLibrary() {
        if (!isLibraryReady) {
            Toast.makeText(getActivity(), R.string.extracting_information_from_books, Toast.LENGTH_LONG)
                 .show();
            return;
        }
        Prefs.get()
             .remove(AppProfile.getCurrent(), 0);
        layoutError.setVisibility(View.GONE);
        recyclerView.scrollToPosition(0);
        seachAll();
        ((AdsFragmentActivity) getActivity()).showInterstitialNoFinish();
    }

    @Override public void notifyFragment() {
        LOG.d("SeachFragment2", "notifyFragment");
        if (searchAdapter != null) {
            searchAdapter.notifyDataSetChanged();
        }
        if (!BooksService.isRunning) {
            isLibraryReady = true;
            setSearchHint(R.string.library);

//            if(AppsConfig.IS_LOG){
//                setSearchHint(Apps.getApplicationName(getContext()));
//            }

        }
    }

    @Override public void resetFragment() {
        LOG.d("SeachFragment2", "resetFragment");
        if (handler != null) {
            handler.postDelayed(new Runnable() {
                @Override public void run() {
                    onGridList();
                    searchAndOrderAsync();
                }
            }, 150);
        }
    }

    @Override public void onDestroy() {
        super.onDestroy();
        LOG.d("SearchFragment2 onDestroy");
        LocalBroadcastManager.getInstance(getActivity())
                             .unregisterReceiver(broadcastReceiver);
        cacheItems = null;

    }

    /** The shelf said nothing when it had nothing; it says so once, here. */
    private void showEmptyState(boolean empty, String searchText) {
        View emptyView = getView() == null ? null : getView().findViewById(R.id.emptyLibrary);
        if (emptyView == null) {
            return;
        }
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (!empty) {
            return;
        }
        // An empty shelf and an empty search are different things: telling a reader with a
        // full library that there are "no books" when their word just missed would alarm.
        final boolean searching = !TxtUtils.isEmpty(searchText);
        TextView title = emptyView.findViewById(R.id.emptyTitle);
        TextView hint = emptyView.findViewById(R.id.emptyHint);
        if (title != null) {
            title.setText(searching ? "No matches" : "No books yet");
        }
        if (hint != null) {
            hint.setText(searching ? "Try another word."
                    : "Books in Download, on an SD card or in a synced folder appear here.");
        }
        // A miss is not the moment to hand out folders.
        View addFolder = emptyView.findViewById(R.id.emptyAddFolder);
        if (addFolder != null) {
            addFolder.setVisibility(searching ? View.GONE : View.VISIBLE);
        }
    }


    /**
     * The one book most worth going back to, offered before the list.
     *
     * <p>Lives inside the chrome container rather than beside the list: the list is pulled up
     * under the chrome by a negative margin, so a sibling view would simply be covered.
     */
    private void updateContinueCard() {
        View root = getView();
        if (root == null) {
            return;
        }
        View card = root.findViewById(R.id.continueCard);
        if (card == null) {
            return;
        }
        List<FileMeta> recent = AppData.get().getAllRecent(false);
        if (recent == null || recent.isEmpty()) {
            card.setVisibility(View.GONE);
            return;
        }
        final FileMeta book = recent.get(0);
        if (book == null || book.getPath() == null) {
            card.setVisibility(View.GONE);
            return;
        }
        // The recent list can outlive the file (deleted elsewhere): offering a book
        // that no longer opens would turn the first tap of the day into an error.
        if (!ExtUtils.isExteralSD(book.getPath()) && !Clouds.isCloud(book.getPath())
                && !new File(book.getPath()).exists()) {
            card.setVisibility(View.GONE);
            return;
        }
        TextView title = card.findViewById(R.id.continueTitle);
        TextView progress = card.findViewById(R.id.continueProgress);
        ImageView cover = card.findViewById(R.id.continueCover);

        title.setText(book.getTitle() == null ? ExtUtils.getFileName(book.getPath()) : book.getTitle());

        // The word for it is already above the title; this line only has to say how far in.
        Float percent = book.getIsRecentProgress();
        int pct = percent == null ? 0 : Math.round(percent * 100);
        progress.setText(pct > 0 ? pct + "%" : "");
        View bar = card.findViewById(R.id.continueBar);
        if (bar != null) {
            bar.setVisibility(pct > 0 ? View.VISIBLE : View.GONE);
            if (bar instanceof ProgressBar) {
                ((ProgressBar) bar).setProgress(pct);
            }
        }

        if (cover != null) {
            IMG.getCoverPageWithEffect(cover.getContext(), book.getPath(), null).into(cover);
        }

        card.setOnClickListener(v -> ExtUtils.showDocumentWithoutDialog(getActivity(), new File(book.getPath()), null));
        // The hero card is the Recent page's; the library is a shelf now.
        card.setVisibility(View.GONE);
    }

}
