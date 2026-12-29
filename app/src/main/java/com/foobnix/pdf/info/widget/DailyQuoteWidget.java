package com.foobnix.pdf.info.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import com.foobnix.android.utils.LOG;
import com.foobnix.android.utils.TxtUtils;
import com.foobnix.model.AppAnnotation;
import com.foobnix.model.ReadingStats;
import com.foobnix.pdf.info.AnnotationsData;
import com.foobnix.pdf.info.ExtUtils;
import com.foobnix.pdf.info.R;
import com.foobnix.ui2.MainTabs2;

import java.util.Calendar;
import java.util.List;

/**
 * Museum warm-paper Home Screen Widget displaying the reader's latest book highlight
 * (or a rotating timeless public-domain literary quote) paired with their local reading streak.
 */
public class DailyQuoteWidget extends AppWidgetProvider {

    private static final String[][] FALLBACK_QUOTES = {
            {"You have power over your mind — not outside events. Realize this, and you will find strength.", "Meditations · Marcus Aurelius"},
            {"There is no friend as loyal as a book, and no quiet room richer than a page.", "VeliRead · Quiet Reading"},
            {"We suffer more often in imagination than in reality. Spend your quiet hours well.", "Letters from a Stoic · Seneca"},
            {"I declare after all there is no enjoyment like reading!", "Pride and Prejudice · Jane Austen"},
            {"I went to the woods because I wished to live deliberately.", "Walden · Henry David Thoreau"}
    };

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        if (context == null || appWidgetManager == null || appWidgetIds == null) return;
        for (int widgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId);
        }
    }

    public static void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        try {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_daily_quote);
            String quote = null;
            String source = null;

            try {
                List<AppAnnotation> marks = AnnotationsData.get().all();
                if (marks != null && !marks.isEmpty()) {
                    for (AppAnnotation m : marks) {
                        if (m != null && TxtUtils.isNotEmpty(m.text) && m.text.trim().length() >= 8) {
                            quote = m.text.replace('\n', ' ').trim();
                            if (quote.length() > 140) {
                                quote = quote.substring(0, 139) + "\u2026";
                            }
                            String path = m.getPath();
                            source = TxtUtils.isNotEmpty(path)
                                    ? ExtUtils.getFileNameWithoutExt(ExtUtils.getFileName(path))
                                    : "VeliRead";
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }

            if (TxtUtils.isEmpty(quote)) {
                int day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
                String[] pick = FALLBACK_QUOTES[day % FALLBACK_QUOTES.length];
                quote = pick[0];
                source = pick[1];
            }

            int streak = ReadingStats.getCurrentStreak(context);
            String badge = streak > 0 ? ("VELIREAD  \u00B7  " + streak + "D STREAK") : "VELIREAD  \u00B7  LOCAL LIBRARY · OFFLINE";

            views.setTextViewText(R.id.widgetQuoteEyebrow, badge);
            views.setTextViewText(R.id.widgetQuoteText, "\u201C" + quote + "\u201D");
            views.setTextViewText(R.id.widgetQuoteSource, "\u2014 " + source);

            Intent openIntent = new Intent(context, MainTabs2.class);
            openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi = PendingIntent.getActivity(
                    context, widgetId, openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.widgetQuoteRoot, pi);

            manager.updateAppWidget(widgetId, views);
        } catch (Throwable e) {
            LOG.e(e);
        }
    }
}
