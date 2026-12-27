package io.github.n3p_tun3.sidekick.ui;

import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.CubicBezierInterpolator;

public final class Snack {
    public static void show(FrameLayout root, String text, String action, Runnable work) {
        LinearLayout bar = Ui.row(root.getContext());
        bar.setPadding(Ui.dp(18), 0, Ui.dp(6), 0);
        bar.setBackground(Ui.round(Theme.getColor(Theme.key_undo_background), 12));
        bar.setClickable(true);
        TextView label = Ui.label(root.getContext(), text, 15, Theme.getColor(Theme.key_undo_infoColor), null);
        label.setMaxLines(2);
        bar.addView(label, Ui.lp(0, Ui.WRAP, 1, 0, 0, 8, 0));
        int away = Ui.dp(80) + Ui.navBottom;
        Runnable hide = () -> bar.animate().translationY(away).setDuration(Motion.ms(200)).withEndAction(() -> root.removeView(bar));
        TextView b = Ui.button(root.getContext(), action, false, v -> {
            v.setEnabled(false);
            bar.removeCallbacks(hide);
            hide.run();
            work.run();
        });
        b.setBackground(Ui.ripple(null, 12));
        b.setTextColor(Theme.getColor(Theme.key_undo_cancelColor));
        bar.addView(b);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(Ui.MATCH, Ui.WRAP, Gravity.BOTTOM);
        p.setMargins(Ui.dp(8), 0, Ui.dp(8), Ui.navBottom + Ui.dp(8));
        root.addView(bar, p);
        bar.setTranslationY(away);
        bar.animate().translationY(0).setDuration(Motion.ms(250)).setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT);
        bar.postDelayed(hide, 5000);
    }

    private Snack() {}
}
