package io.github.n3p_tun3.sidekick.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import io.github.n3p_tun3.sidekick.MainActivity;

import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.CubicBezierInterpolator;

/** Bottom sheet that follows the finger. Lives in the activity's own window, so it opens without a Dialog's delay. */
public final class Sheet extends FrameLayout {
    final LinearLayout content;
    private final MainActivity act;
    private final ScrollView panel;
    private final int slop;
    private float shown, downY;
    private boolean dragging, closing;
    private ValueAnimator anim;
    private VelocityTracker velocity;

    Sheet(MainActivity act, String title) {
        super(act);
        this.act = act;
        slop = ViewConfiguration.get(act).getScaledTouchSlop();
        setClickable(true);
        content = Ui.column(act);
        View handle = new View(act);
        handle.setBackground(Ui.round(Ui.alpha(Ui.text, 0.12f), 2));
        LinearLayout.LayoutParams p = Ui.lp(40, 4, 0, 0, 0, 0, 18);
        p.gravity = Gravity.CENTER_HORIZONTAL;
        content.addView(handle, p);
        content.addView(Ui.label(act, title, 24, Ui.text, Ui.BOLD), Ui.fill(Ui.WRAP, 0, 0, 0, 16));
        panel = new ScrollView(act);
        panel.setVerticalScrollBarEnabled(false);
        panel.setOverScrollMode(OVER_SCROLL_NEVER);
        panel.setClickable(true);
        GradientDrawable shape = Ui.round(Theme.getColor(Theme.key_dialogBackground), 0);
        float r = Ui.dp(24);
        shape.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        panel.setBackground(shape);
        panel.addView(content);
        addView(panel, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        setOnClickListener(v -> dismiss());
        insets();
    }

    void option(int name, int icon, int color, OnClickListener work) {
        TextView t = Ui.label(act, act.getString(name), 16, color, null);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0);
        t.setCompoundDrawableTintList(ColorStateList.valueOf(color));
        t.setCompoundDrawablePadding(Ui.dp(20));
        t.setBackground(Ui.ripple(null, 12));
        t.setPadding(Ui.dp(4), 0, Ui.dp(4), 0);
        t.setOnClickListener(v -> {
            dismiss();
            work.onClick(v);
        });
        content.addView(t, Ui.fill(52, 0, 0, 0, 0));
    }

    public void insets() {
        panel.setPadding(Ui.dp(20), Ui.dp(12), Ui.dp(20), Math.max(Ui.navBottom, Ui.ime) + Ui.dp(16));
        setPadding(0, Ui.top + Ui.dp(24), 0, 0);
    }

    void show() {
        act.addSheet(this);
        panel.setVisibility(INVISIBLE);
        getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                getViewTreeObserver().removeOnPreDrawListener(this);
                panel.setVisibility(VISIBLE);
                apply(0);
                animate(1, Motion.ms(320));
                return false;
            }
        });
    }

    public void dismiss() {
        if (closing) return;
        closing = true;
        Ui.hideKeyboard(this);
        animate(0, Motion.ms(220));
    }

    private void apply(float v) {
        shown = v;
        panel.setTranslationY(panel.getHeight() * (1 - v));
        setBackgroundColor(Ui.alpha(0xFF000000, 0.5f * v));
    }

    private void animate(float target, long ms) {
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofFloat(shown, target).setDuration(ms);
        anim.setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT);
        anim.addUpdateListener(a -> apply((float) a.getAnimatedValue()));
        if (target == 0) anim.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) { act.removeSheet(Sheet.this); }
        });
        anim.start();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        if (closing) return true;
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
            downY = e.getY();
        } else if (e.getActionMasked() == MotionEvent.ACTION_MOVE && e.getY() - downY > slop
                && downY > panel.getTop() && !panel.canScrollVertically(-1)) {
            if (anim != null) anim.cancel();
            downY = e.getY();
            velocity = VelocityTracker.obtain();
            dragging = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (!dragging) return closing || super.onTouchEvent(e);
        velocity.addMovement(e);
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_MOVE) {
            apply(1 - Ui.clamp((e.getY() - downY) / Math.max(1, panel.getHeight())));
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            velocity.computeCurrentVelocity(1000);
            float v = velocity.getYVelocity();
            velocity.recycle();
            velocity = null;
            dragging = false;
            if (action == MotionEvent.ACTION_UP && (v > Ui.dp(600) || shown < 0.6f)) dismiss();
            else animate(1, Motion.ms(220));
        }
        return true;
    }
}
