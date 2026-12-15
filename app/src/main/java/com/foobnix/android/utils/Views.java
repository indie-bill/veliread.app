package com.foobnix.android.utils;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.PopupWindow.OnDismissListener;
import android.widget.TextView;

import com.foobnix.pdf.info.AppsConfig;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.TintUtil;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class Views {


    public static final Handler handler = new Handler(Looper.getMainLooper());

    public static void visibleInBeta(View view) {
        view.setVisibility(AppsConfig.IS_LOG ? View.VISIBLE : View.GONE);
    }

    public static void visible(final View view, boolean visible) {
        if (view == null) {
            return;
        }
        view.setVisibility(visible ? View.VISIBLE : View.GONE);

    }

    public static void visible(final View... views) {
        for (View v : views) {
            v.setVisibility(View.VISIBLE);
        }

    }

    public static void gone(final View... views) {
        for (View v : views) {
            v.setVisibility(View.GONE);
        }
    }

    public static void showHelpToast(final ImageView anchor) {
        if (anchor == null) {
            return;
        }
        try {
            showHelpToastUnsafe(anchor);
        } catch (Exception e) {
            LOG.e(e);
        }

    }

    private static void showHelpToastUnsafe(final ImageView anchor) {
        Context context = anchor.getContext();
        TextView textView = new TextView(context);
        textView.setGravity(Gravity.CENTER);
        textView.setTextColor(Color.WHITE);
        // textView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        textView.setTextSize(16);
        textView.setBackgroundResource(R.drawable.bg_my_toast);
        textView.setText(anchor.getContentDescription());
        textView.setFocusable(true);
        textView.setFocusableInTouchMode(true);

        // The hint used to tint the anchor's own mark yellow and leave it yellow while the
        // popup stood. The reading chrome paints its marks in ink and restores them when it
        // repaints, so the popup draws a copy of the mark in the toast's white instead.
        Drawable mark = null;
        try {
            Drawable source = anchor.getDrawable();
            if (source != null && source.getConstantState() != null) {
                mark = source.getConstantState().newDrawable().mutate();
                TintUtil.setDrawableTint(mark, Color.WHITE);
            }
        } catch (Exception e) {
            LOG.e(e);
        }
        textView.setCompoundDrawablesWithIntrinsicBounds(mark, null, null, null);
        int dp = Dips.dpToPx(8);
        textView.setCompoundDrawablePadding(dp * 2);
        textView.setPadding(dp * 2, dp, dp * 2, dp);

        final PopupWindow mPopupWindow = new PopupWindow(textView, LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        mPopupWindow.setFocusable(true);
        // A bar at the head of the screen has no room above it for a popup; put the hint
        // under the mark it names, and keep it above a mark near the foot of the page.
        boolean anchorNearTop = false;
        try {
            final int[] location = new int[2];
            anchor.getLocationOnScreen(location);
            anchorNearTop = location[1] < Dips.screenHeight() / 2;
        } catch (Exception e) {
            LOG.e(e);
        }
        mPopupWindow.showAsDropDown(anchor, 0, anchorNearTop ? Dips.dpToPx(8) : -Dips.dpToPx(180));

        mPopupWindow.setOnDismissListener(new OnDismissListener() {

            @Override
            public void onDismiss() {
                // The mark is the screen's own; its colour is left exactly as it was.
            }
        });

        textView.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                mPopupWindow.dismiss();
            }
        });

        anchor.getHandler().postDelayed(new Runnable() {

            @Override
            public void run() {
                try {
                    mPopupWindow.dismiss();
                } catch (Exception e) {
                    LOG.e(e);
                }
            }
        }, 5000);

        Keyboards.hideNavigation((Activity) anchor.getContext());

    }

    /**
     * The overflow menu of the reading bar: the tools the bar is too small to carry, by name.
     * Each row keeps the action's own mark and label and clicks the action's own view, so the
     * listeners stay exactly where they were; only their door through the chrome changed.
     */
    public static void showActionMenu(final Activity activity, final View anchor, final View... actions) {
        if (activity == null || anchor == null || actions == null) {
            return;
        }
        try {
            final Context context = anchor.getContext();
            final int ink = TintUtil.chromeInk();

            final LinearLayout list = new LinearLayout(context);
            list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(Dips.dpToPx(6), Dips.dpToPx(6), Dips.dpToPx(6), Dips.dpToPx(6));
            GradientDrawable paper = new GradientDrawable();
            paper.setColor(TintUtil.chromeSurface());
            paper.setCornerRadius(Dips.dpToPx(14));
            paper.setStroke(Math.max(1, Dips.DP_1), TintUtil.chromeHairline());
            list.setBackground(paper);

            final PopupWindow[] holder = new PopupWindow[1];
            for (final View action : actions) {
                if (action == null) {
                    continue;
                }
                final LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(Dips.dpToPx(12), Dips.dpToPx(9), Dips.dpToPx(12), Dips.dpToPx(9));
                row.setBackground(context.getResources().getDrawable(android.R.drawable.list_selector_background));

                final ImageView mark = new ImageView(context);
                mark.setLayoutParams(new LinearLayout.LayoutParams(Dips.dpToPx(20), Dips.dpToPx(20)));
                if (action instanceof ImageView) {
                    Drawable source = ((ImageView) action).getDrawable();
                    if (source != null && source.getConstantState() != null) {
                        try {
                            Drawable copy = source.getConstantState().newDrawable().mutate();
                            TintUtil.setDrawableTint(copy, ink);
                            mark.setImageDrawable(copy);
                        } catch (Exception e) {
                            LOG.e(e);
                        }
                    }
                }
                row.addView(mark);

                final TextView label = new TextView(context);
                label.setSingleLine(true);
                label.setTextColor(ink);
                label.setTextSize(14);
                label.setPadding(Dips.dpToPx(12), 0, Dips.dpToPx(4), 0);
                CharSequence text = action.getContentDescription();
                if (text == null && action instanceof TextView) {
                    text = ((TextView) action).getText();
                }
                label.setText(text == null ? "" : text);
                LinearLayout.LayoutParams labelParams =
                        new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                row.addView(label, labelParams);

                row.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            if (holder[0] != null) {
                                holder[0].dismiss();
                            }
                        } catch (Exception e) {
                            LOG.e(e);
                        }
                        action.performClick();
                    }
                });
                list.addView(row);
            }

            final PopupWindow popup = new PopupWindow(list, Dips.dpToPx(232), LinearLayout.LayoutParams.WRAP_CONTENT);
            popup.setOutsideTouchable(true);
            popup.setFocusable(true);
            popup.setBackgroundDrawable(new BitmapDrawable());
            popup.setElevation(Dips.dpToPx(8));
            holder[0] = popup;
            popup.showAsDropDown(anchor, -Dips.dpToPx(196), Dips.dpToPx(4));
        } catch (Exception e) {
            LOG.e(e);
        }
    }

    public static View activate(View view, boolean isActive) {
        view.setFocusable(isActive);
        view.setFocusableInTouchMode(isActive);
        view.setClickable(isActive);
        return view;
    }

    public static View find(final Object o, final int resId) {
        if (o instanceof Activity) {
            return ((Activity) o).findViewById(resId);
        }
        if (o instanceof View) {
            return ((View) o).findViewById(resId);
        }
        return null;
    }

    public static List<View> findAll(final Object av, final int... resIds) {
        List<View> res = new ArrayList<View>(resIds.length);
        for (int id : resIds) {
            res.add(find(av, id));
        }
        return res;
    }

    public static View findView(final Activity a, final View v, final int viewId) {
        if (a != null) {
            return a.findViewById(viewId);
        }
        return v.findViewById(viewId);
    }

    public static View click(final View v, final int resId, final OnClickListener onClick) {
        View findViewById = v.findViewById(resId);
        if (onClick != null) {
            findViewById.setOnClickListener(onClick);
        }
        return findViewById;
    }

    public static View click(final Activity a, final int resId, final OnClickListener onClick) {
        View findViewById = a.findViewById(resId);
        if (onClick != null) {
            findViewById.setOnClickListener(onClick);
        }
        return findViewById;
    }

    public static TextView newText(Context c, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        return t;
    }

    public static FrameLayout newFrameLayout(Context c, View view) {
        FrameLayout t = new FrameLayout(c);
        t.addView(view);
        return t;
    }

    public static TextView text(final Object view, final int resId) {
        return (TextView) find(view, resId);
    }

    public static EditText editText(final Object view, final int resId) {
        return (EditText) find(view, resId);
    }

    public static Button button(final Object view, final int resId) {
        return (Button) find(view, resId);
    }

    public static ImageView image(final Object view, final int resId) {
        return (ImageView) find(view, resId);
    }

    public static TextView text(final Object view, final int resId, final String text) {
        TextView textView = (TextView) find(view, resId);
        textView.setText(text);
        return textView;
    }

    public static TextView text(final Object view, final int resId, final int msgId) {
        TextView textView = (TextView) find(view, resId);
        textView.setText(msgId);
        return textView;
    }

    public static TextView htmlText(final Object view, final int resId, final String htmlText) {
        TextView textView = (TextView) find(view, resId);
        if (htmlText == null) {
            textView.setText("");
        } else {
            if (htmlText.contains("<")) {
                textView.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));
            } else {
                textView.setText(htmlText);
            }
        }
        return textView;
    }

    public static TextView textIfFind(Object view, final int resId, final String text) {
        TextView textView = (TextView) find(view, resId);
        if (textView != null) {
            textView.setText(text);
        }
        return textView;
    }

    public static void gone(final Object view, final int... resIds) {
        for (int resId : resIds) {
            View viewById = find(view, resId);
            if (viewById != null) {
                viewById.setVisibility(View.GONE);
            }
        }
    }

    public static void unselect(final Object view, final int... resIds) {
        for (int resId : resIds) {
            View viewById = find(view, resId);
            viewById.setSelected(false);
        }
    }

    public static void unselect(final List<View> viewIds) {
        for (View view : viewIds) {
            view.setSelected(false);
        }
    }

    public static void unselect(final View... viewIds) {
        for (View view : viewIds) {
            view.setSelected(false);
        }
    }

    public static void unchecked(final View... viewIds) {
        for (View view : viewIds) {
            view.setSelected(false);
        }
    }

    public static void unselectChilds(final LinearLayout layout) {
        for (int i = 0; i < layout.getChildCount(); i++) {
            layout.getChildAt(i).setSelected(false);
        }
    }

    public static void uncheckedChilds(final LinearLayout layout) {
        for (int i = 0; i < layout.getChildCount(); i++) {
            View childAt = layout.getChildAt(i);
            if (childAt instanceof CheckBox) {
                ((CheckBox) childAt).setChecked(false);
            }
        }
    }

    public static void forAllChilds(final LinearLayout layout, String field, Object value) {
        for (int i = 0; i < layout.getChildCount(); i++) {
            View childAt = layout.getChildAt(i);

            try {
                Field field2 = childAt.getClass().getField(field);
                field2.setAccessible(true);
                field2.set(childAt, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static <T> List<T> findChilds(final ViewGroup layout, Class<T> type) {
        List<T> childs = new ArrayList<T>();
        for (int i = 0; i < layout.getChildCount(); i++) {
            View childAt = layout.getChildAt(i);
            if (childAt.getVisibility() == View.VISIBLE && childAt instanceof ViewGroup) {
                childs.addAll(findChilds((ViewGroup) childAt, type));
            } else if (childAt.getVisibility() == View.VISIBLE && childAt.getClass().equals(type)) {
                childs.add((T) childAt);
            }
        }
        return childs;
    }

    public static void setListViewHeightBasedOnChildren(final ListView listView) {
        ListAdapter listAdapter = listView.getAdapter();
        if (listAdapter == null) {
            // pre-condition
            return;
        }

        int totalHeight = 0;
        for (int i = 0; i < listAdapter.getCount(); i++) {
            View listItem = listAdapter.getView(i, null, listView);
            listItem.measure(0, 0);
            totalHeight += listItem.getMeasuredHeight();
        }

        ViewGroup.LayoutParams params = listView.getLayoutParams();
        params.height = totalHeight + (listView.getDividerHeight() * (listAdapter.getCount() - 1));
        listView.setLayoutParams(params);
    }

    public static void setBackground(View view, Bitmap bitmap) {
        view.setBackground(new BitmapDrawable(Resources.getSystem(), bitmap));
    }

}
