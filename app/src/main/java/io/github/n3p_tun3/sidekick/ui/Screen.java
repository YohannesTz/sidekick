package io.github.n3p_tun3.sidekick.ui;

import android.view.View;

import io.github.n3p_tun3.sidekick.GuardState;
import io.github.n3p_tun3.sidekick.MainActivity;

/** Covered pages skip updates until they show again. */
public abstract class Screen {
    final MainActivity act;
    private View view;
    private boolean stale;

    Screen(MainActivity act) { this.act = act; }

    public final View view() {
        if (view == null) {
            view = create();
            if (view.getBackground() == null) view.setBackgroundColor(Ui.bg);
            view.setClickable(true);
            onInsets();
            onData(act.state(), false);
        }
        return view;
    }

    public final void data(GuardState s) {
        if (view.isShown()) onData(s, true); else stale = true;
    }

    public final void flush() {
        if (!stale) return;
        stale = false;
        onData(act.state(), false);
    }

    abstract View create();
    public void onInsets() {}
    void onData(GuardState s, boolean animate) {}
    public boolean onBack() { return false; }
    public void destroy() {}
}
