package io.github.n3p_tun3.sidekick.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.View;

import org.telegram.messenger.SharedConfig;
import org.telegram.ui.Components.CubicBezierInterpolator;


/**
 * Decides how much movement this phone gets, from Telegram's device performance class. Battery saver counts as a slow phone.
 */
public final class Motion {
    static int level = SharedConfig.PERFORMANCE_CLASS_AVERAGE;

    public static void refresh(Context c) {
        SharedConfig.init(c, -1);
        level = c.getSystemService(PowerManager.class).isPowerSaveMode() ? SharedConfig.PERFORMANCE_CLASS_LOW : SharedConfig.getDevicePerformanceClass();
    }

    static boolean rich() { return level >= SharedConfig.PERFORMANCE_CLASS_AVERAGE; }
    public static long ms(long v) { return rich() ? v : v * 2 / 3; }

    /** Eases to its latest target while the view draws. Retargeting starts from the current value, so it never jumps. */
    static final class Value {
        private final View view;
        private final long duration;
        private float from, target, value;
        private long start;

        Value(View view, long duration, float initial) {
            this.view = view;
            this.duration = duration;
            from = target = value = initial;
        }

        float to(float v) {
            if (!rich() || !ValueAnimator.areAnimatorsEnabled()) return from = target = value = v;
            long now = SystemClock.uptimeMillis();
            if (v != target) {
                from = value;
                target = v;
                start = now;
            }
            if (value != target) {
                float t = Math.min(1, (now - start) / (float) duration);
                value = t >= 1 ? target : from + (target - from) * CubicBezierInterpolator.EASE_OUT_QUINT.getInterpolation(t);
                view.postInvalidateOnAnimation();
            }
            return value;
        }
    }

    private Motion() {}
}
