package io.github.n3p_tun3.sidekick.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import io.github.n3p_tun3.sidekick.Guard;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

public final class Ui {
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    public static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);
    static final Typeface MEDIUM = AndroidUtilities.getTypeface(null);

    public static boolean dark;
    public static int bg;
    static int surface, fill, text, muted, accent, onAccent, red;
    public static int top, navBottom, ime;

    public static void applyTheme(Context c) {
        int theme = Guard.theme(c);
        dark = theme == Guard.THEME_DARK || theme == Guard.THEME_SYSTEM && (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        Theme.apply(dark);
        bg = Theme.getColor(Theme.key_windowBackgroundGray);
        surface = Theme.getColor(Theme.key_windowBackgroundWhite);
        fill = Theme.getColor(Theme.key_windowBackgroundWhiteInputField);
        text = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        muted = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2);
        accent = Theme.getColor(Theme.key_featuredStickers_addButton);
        onAccent = Theme.getColor(Theme.key_featuredStickers_buttonText);
        red = Theme.getColor(Theme.key_windowBackgroundWhiteRedText5);
    }

    static int dp(float v) { return Math.round(v * AndroidUtilities.density); }
    static float sp(float v) { return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, Resources.getSystem().getDisplayMetrics()); }
    static float clamp(float v) { return Math.max(0, Math.min(1, v)); }
    static int alpha(int color, float a) { return Color.argb(Math.round(Color.alpha(color) * a), Color.red(color), Color.green(color), Color.blue(color)); }

    static GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    static Drawable ripple(Drawable content, float radius) {
        return new RippleDrawable(ColorStateList.valueOf(alpha(text, 0.10f)), content, round(Color.WHITE, radius));
    }

    static TextView label(Context c, String s, float size, int color, Typeface face) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(face);
        return t;
    }

    static TextView button(Context c, String s, boolean filled, View.OnClickListener l) {
        TextView t = label(c, s, 16, filled ? onAccent : text, BOLD);
        t.setGravity(Gravity.CENTER);
        t.setMinHeight(dp(48));
        t.setPadding(dp(16), dp(8), dp(16), dp(8));
        t.setBackground(filled ? Theme.createSimpleSelectorRoundRectDrawable(dp(12), accent, Theme.getColor(Theme.key_featuredStickers_addButtonPressed))
                : ripple(round(fill, 12), 12));
        t.setOnClickListener(l);
        return t;
    }

    static ImageView icon(Context c, int res, int color, String description, View.OnClickListener l) {
        ImageView v = new ImageView(c);
        v.setImageResource(res);
        v.setImageTintList(ColorStateList.valueOf(color));
        v.setScaleType(ImageView.ScaleType.CENTER);
        v.setBackground(Theme.createSelectorDrawable(alpha(color, 0.2f)));
        v.setContentDescription(description);
        v.setOnClickListener(l);
        return v;
    }

    static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    static LinearLayout.LayoutParams lp(int w, int h, float weight, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w > 0 ? dp(w) : w, h > 0 ? dp(h) : h, weight);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    static LinearLayout.LayoutParams fill(int h, int l, int t, int r, int b) { return lp(MATCH, h, 0, l, t, r, b); }

    static void hideKeyboard(View v) {
        v.getContext().getSystemService(InputMethodManager.class).hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    static void showKeyboard(View v) {
        v.requestFocus();
        v.getContext().getSystemService(InputMethodManager.class).showSoftInput(v, 0);
    }

    private Ui() {}
}
