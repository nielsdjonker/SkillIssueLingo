package com.skillissuelingo.app;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

/** Shared native-UI helpers: dark-first palette (light optional) and rounded shapes. */
final class Ui {
    private Ui() {}

    static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    /** Status-bar height, for edge-to-edge padding (API 35 enforces edge-to-edge). */
    static int statusBarHeight(Context c) {
        int id = c.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? c.getResources().getDimensionPixelSize(id) : dp(c, 24);
    }

    static int bg(boolean dark)      { return Color.parseColor(dark ? "#0D1117" : "#F4F7FB"); }
    static int card(boolean dark)    { return Color.parseColor(dark ? "#1A2230" : "#FFFFFF"); }
    static int card2(boolean dark)   { return Color.parseColor(dark ? "#212B3B" : "#EEF3FA"); }
    static int line(boolean dark)    { return Color.parseColor(dark ? "#2C3A4F" : "#D7E1EE"); }
    static int text(boolean dark)    { return Color.parseColor(dark ? "#EEF2F8" : "#16202E"); }
    static int muted(boolean dark)   { return Color.parseColor(dark ? "#9FB0C3" : "#5B6B7F"); }

    static final int GREEN = Color.parseColor("#58CC02");
    static final int GREEN_DARK = Color.parseColor("#46A302");
    static final int BLUE = Color.parseColor("#1CB0F6");
    static final int RED = Color.parseColor("#FF4B4B");
    static final int GOLD = Color.parseColor("#FFC800");

    static GradientDrawable rounded(int fillColor, int strokeColor, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(radiusPx);
        d.setColor(fillColor);
        if (strokeColor != 0) d.setStroke(dpStroke(), strokeColor);
        return d;
    }

    static GradientDrawable circle(int fillColor) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(fillColor);
        return d;
    }

    private static int dpStroke() { return 2; }

    static TextView label(Context c, boolean dark, String s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        return t;
    }

    static void margins(View v, Context c, int left, int top, int right, int bottom) {
        android.widget.LinearLayout.LayoutParams lp =
                new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(c, left), dp(c, top), dp(c, right), dp(c, bottom));
        v.setLayoutParams(lp);
    }
}
