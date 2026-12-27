package io.github.n3p_tun3.sidekick.ui;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import io.github.n3p_tun3.sidekick.Apps;
import io.github.n3p_tun3.sidekick.GuardState;
import io.github.n3p_tun3.sidekick.MainActivity;
import io.github.n3p_tun3.sidekick.R;

public final class SetupScreen extends Screen {
    private ScrollView scroll;
    private LinearLayout body;
    private Step permission, usage;
    private TextView done;

    public SetupScreen(MainActivity act) { super(act); }

    @Override
    View create() {
        scroll = new ScrollView(act);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.addView(body = Ui.column(act));

        ImageView mask = new ImageView(act);
        mask.setImageResource(R.drawable.ic_mask);
        mask.setColorFilter(Ui.onAccent);
        mask.setPadding(Ui.dp(12), Ui.dp(12), Ui.dp(12), Ui.dp(12));
        mask.setBackground(Ui.round(Ui.accent, 32));
        body.addView(mask, Ui.lp(64, 64, 0, 0, 0, 0, 0));
        body.addView(Ui.label(act, act.getString(R.string.setup_title), 26, Ui.text, Ui.BOLD), Ui.fill(Ui.WRAP, 0, 16, 0, 0));
        body.addView(Ui.label(act, act.getString(R.string.setup_intro), 16, Ui.muted, null), Ui.fill(Ui.WRAP, 0, 8, 0, 8));

        String pkg = act.getPackageName();
        permission = new Step("1", R.string.setup_step1_title, R.string.setup_step1_done);
        permission.text(R.string.setup_step1_body);
        permission.command("adb shell pm grant " + pkg + " android.permission.WRITE_SECURE_SETTINGS");
        permission.text(R.string.setup_step1_waiting);

        usage = new Step("2", R.string.setup_step2_title, R.string.setup_step2_done);
        usage.text(R.string.setup_step2_body);
        usage.more.addView(Ui.button(act, act.getString(R.string.setup_step2_button), false, v -> Apps.openUsageAccessSettings(act)), Ui.fill(Ui.WRAP, 0, 12, 0, 0));
        usage.text(R.string.setup_step2_adb);
        usage.command("adb shell appops set " + pkg + " GET_USAGE_STATS allow");

        done = Ui.button(act, act.getString(R.string.setup_done), true, v -> act.finishSetup());
        body.addView(done, Ui.fill(Ui.WRAP, 0, 24, 0, 0));
        return scroll;
    }

    @Override
    public void onInsets() { scroll.setPadding(Ui.dp(20), Ui.top + Ui.dp(24), Ui.dp(20), Ui.navBottom + Ui.dp(24)); }

    @Override
    void onData(GuardState s, boolean animate) {
        permission.done(s.hasPermission());
        usage.done(s.hasUsageAccess());
        done.setEnabled(s.hasPermission());
        done.setAlpha(s.hasPermission() ? 1 : 0.4f);
    }

    private final class Step {
        final LinearLayout more = Ui.column(act);
        private final TextView badge, finished;
        private final String number;

        Step(String number, int title, int doneText) {
            this.number = number;
            LinearLayout card = Ui.column(act);
            card.setBackground(Ui.round(Ui.surface, 16));
            card.setPadding(Ui.dp(16), Ui.dp(16), Ui.dp(16), Ui.dp(16));
            LinearLayout head = Ui.row(act);
            badge = Ui.label(act, number, 14, Ui.onAccent, Ui.BOLD);
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(Ui.round(Ui.accent, 14));
            head.addView(badge, Ui.lp(28, 28, 0, 0, 0, 12, 0));
            head.addView(Ui.label(act, act.getString(title), 16, Ui.text, Ui.BOLD), Ui.lp(0, Ui.WRAP, 1, 0, 0, 0, 0));
            card.addView(head);
            card.addView(finished = Ui.label(act, act.getString(doneText), 14, Ui.accent, null), Ui.fill(Ui.WRAP, 40, 4, 0, 0));
            card.addView(more);
            body.addView(card, Ui.fill(Ui.WRAP, 0, 16, 0, 0));
        }

        void text(int s) { more.addView(Ui.label(act, act.getString(s), 14, Ui.muted, null), Ui.fill(Ui.WRAP, 0, 12, 0, 0)); }

        void command(String s) {
            LinearLayout row = Ui.row(act);
            row.setBackground(Ui.round(Ui.fill, 12));
            TextView t = Ui.label(act, s, 13, Ui.text, Typeface.MONOSPACE);
            t.setPadding(Ui.dp(12), Ui.dp(10), 0, Ui.dp(10));
            row.addView(t, Ui.lp(0, Ui.WRAP, 1, 0, 0, 0, 0));
            TextView copy = Ui.button(act, act.getString(R.string.copy), false, v -> act.copy(s));
            copy.setBackground(Ui.ripple(null, 12));
            copy.setTextColor(Ui.accent);
            row.addView(copy);
            more.addView(row, Ui.fill(Ui.WRAP, 0, 12, 0, 0));
        }

        void done(boolean yes) {
            badge.setText(yes ? "✓" : number);
            finished.setVisibility(yes ? View.VISIBLE : View.GONE);
            more.setVisibility(yes ? View.GONE : View.VISIBLE);
        }
    }
}
