package io.github.n3p_tun3.sidekick.ui;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.Components.CubicBezierInterpolator;

/** A sun that turns into a moon: the rays draw in while a second circle bites into the disc. */
final class DayNightDrawable extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path disc = new Path(), bite = new Path();
    private float moon;

    DayNightDrawable(int color, boolean night) {
        paint.setColor(color);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(Ui.dp(2));
        moon = night ? 1 : 0;
    }

    void showNight(boolean night) { moon = night ? 1 : 0; }

    void animateTo(boolean night) {
        ValueAnimator a = ValueAnimator.ofFloat(moon, night ? 1 : 0).setDuration(Motion.ms(450));
        a.setInterpolator(CubicBezierInterpolator.EASE_BOTH);
        a.addUpdateListener(v -> {
            moon = (float) v.getAnimatedValue();
            invalidateSelf();
        });
        a.start();
    }

    @Override
    public void draw(Canvas c) {
        float r = AndroidUtilities.lerp((float) Ui.dp(5), Ui.dp(9), moon), away = AndroidUtilities.lerp((float) Ui.dp(18), Ui.dp(6), moon);
        c.save();
        c.translate(getBounds().exactCenterX(), getBounds().exactCenterY());
        c.rotate(-60 * moon);
        float rays = 1 - Math.min(1, moon * 2);
        if (rays > 0) for (int i = 0; i < 8; i++) {
            c.drawLine(0, -Ui.dp(8), 0, -Ui.dp(8) - Ui.dp(2.5f) * rays, paint);
            c.rotate(45);
        }
        disc.rewind();
        disc.addCircle(0, 0, r, Path.Direction.CW);
        bite.rewind();
        bite.addCircle(away, 0, r * 0.9f, Path.Direction.CW);
        disc.op(bite, Path.Op.DIFFERENCE);
        c.drawPath(disc, paint);
        c.restore();
    }

    @Override public int getIntrinsicWidth() { return Ui.dp(24); }
    @Override public int getIntrinsicHeight() { return Ui.dp(24); }
    @Override public void setAlpha(int a) { paint.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter f) { paint.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
