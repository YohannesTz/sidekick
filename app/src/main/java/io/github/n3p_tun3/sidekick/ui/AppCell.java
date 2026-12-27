package io.github.n3p_tun3.sidekick.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;

import io.github.n3p_tun3.sidekick.Apps;

import org.telegram.ui.ActionBar.Theme;

/** Icon and two lines, drawn in one view so a list has no nested layouts to measure. */
final class AppCell extends View {
    static final int ICON = Ui.dp(42);
    private final TextPaint title = new TextPaint(Paint.ANTI_ALIAS_FLAG), sub = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final int end;
    private String pkg, titleText = "", subText = "";
    private CharSequence shownTitle = "", shownSub = "";
    private Bitmap icon;
    private boolean divider;
    private int fitted = -1;

    AppCell(Context c, int end) {
        super(c);
        this.end = Ui.dp(end);
        title.setTextSize(Ui.sp(16));
        title.setTypeface(Ui.MEDIUM);
        sub.setTextSize(Ui.sp(14));
        paint.setColor(Ui.fill);
        setBackground(Theme.getSelectorDrawable(true));
    }

    void set(String pkg, String name, String detail, boolean faded, boolean divider) {
        this.divider = divider;
        titleText = name;
        subText = detail;
        title.setColor(faded ? Ui.muted : Ui.text);
        sub.setColor(Ui.muted);
        fitted = -1;
        fit();
        setContentDescription(name + ", " + detail);
        if (!pkg.equals(this.pkg)) {
            this.pkg = pkg;
            icon = Apps.cachedIcon(pkg);
            if (icon == null) Apps.loadIcon(getContext(), pkg, ICON, b -> {
                if (!pkg.equals(this.pkg)) return;
                icon = b;
                invalidate();
            });
        }
        invalidate();
    }

    private void fit() {
        int w = getWidth();
        if (w == 0 || w == fitted) return;
        fitted = w;
        float room = w - Ui.dp(72) - end;
        shownTitle = TextUtils.ellipsize(titleText, title, room, TextUtils.TruncateAt.END);
        shownSub = TextUtils.ellipsize(subText, sub, room, TextUtils.TruncateAt.END);
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(MeasureSpec.getSize(w), (int) Math.max(Ui.dp(64), title.getTextSize() + sub.getTextSize() * 1.35f + Ui.dp(28)));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) { fit(); }

    @Override
    protected void onDraw(Canvas c) {
        float mid = getHeight() / 2f, left = Ui.dp(72);
        if (icon != null) c.drawBitmap(icon, Ui.dp(16), mid - ICON / 2f, paint);
        else c.drawCircle(Ui.dp(16) + ICON / 2f, mid, ICON / 2f, paint);
        c.drawText(shownTitle, 0, shownTitle.length(), left, mid - Ui.dp(4), title);
        c.drawText(shownSub, 0, shownSub.length(), left, mid + Ui.dp(3) - sub.ascent(), sub);
        if (divider) c.drawLine(left, getHeight() - 1, getWidth(), getHeight() - 1, Theme.dividerPaint);
    }
}
