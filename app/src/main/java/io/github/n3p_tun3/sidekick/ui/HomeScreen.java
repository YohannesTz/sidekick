package io.github.n3p_tun3.sidekick.ui;

import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import io.github.n3p_tun3.sidekick.Apps;
import io.github.n3p_tun3.sidekick.GuardState;
import io.github.n3p_tun3.sidekick.InstalledApp;
import io.github.n3p_tun3.sidekick.MainActivity;
import io.github.n3p_tun3.sidekick.R;

import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.ShadowSectionCell;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class HomeScreen extends Page {
    private StatusCell status;
    private LinearLayout tips, apps;
    private ImageView add;
    private Set<String> shown;
    private Boolean usageTip, servicesTip;

    public HomeScreen(MainActivity act) { super(act, R.string.app_name, false); }

    @Override
    View create() {
        View all = super.create();
        bar.action(R.drawable.ic_settings, act.getString(R.string.settings), v -> act.push(new SettingsScreen(act)));
        add = Ui.icon(act, R.drawable.ic_add, Theme.getColor(Theme.key_chats_actionIcon), act.getString(R.string.add_app), v -> act.push(new PickerScreen(act)));
        add.setBackground(Theme.createSimpleSelectorCircleDrawable(Ui.dp(56), Theme.getColor(Theme.key_chats_actionBackground), Theme.getColor(Theme.key_chats_actionPressedBackground)));
        add.setElevation(Ui.dp(4));
        frame.addView(add, new FrameLayout.LayoutParams(Ui.dp(56), Ui.dp(56), Gravity.END | Gravity.BOTTOM));
        return all;
    }

    @Override
    void fill() {
        add(status = new StatusCell(act));
        add(tips = Ui.column(act));
        gap();
        header(R.string.apps_header);
        add(apps = Ui.column(act));
        info(act.getString(R.string.apps_info));
    }

    @Override
    public void onInsets() {
        super.onInsets();
        scroll.setPadding(0, 0, 0, Ui.navBottom + Ui.dp(88));
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) add.getLayoutParams();
        p.setMargins(0, 0, Ui.dp(16), Ui.navBottom + Ui.dp(16));
        add.setLayoutParams(p);
    }

    @Override
    void onData(GuardState s, boolean animate) {
        status.set(s, animate);
        boolean usage = !s.hasUsageAccess();
        if (usageTip == null || usage != usageTip || s.suggestPausing() != servicesTip) {
            usageTip = usage;
            servicesTip = s.suggestPausing();
            tips.removeAllViews();
            if (usage) tip(R.string.usage_banner, R.string.allow, v -> Apps.openUsageAccessSettings(act));
            if (servicesTip) tip(R.string.services_banner, R.string.choose, v -> act.push(new ServicesScreen(act)));
        }
        if (!s.protectedApps().equals(shown)) {
            shown = s.protectedApps();
            fillApps();
        }
    }

    /** An app may have been installed or removed while Sidekick was in the background. */
    public void recheckApps() { if (shown != null) fillApps(); }

    private void tip(int text, int action, View.OnClickListener l) {
        tips.addView(new ShadowSectionCell(act), new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP));
        LinearLayout row = Ui.row(act);
        row.setBackgroundColor(Ui.surface);
        row.setPadding(Ui.dp(21), Ui.dp(10), Ui.dp(10), Ui.dp(10));
        row.addView(Ui.label(act, act.getString(text), 14, Ui.text, null), Ui.lp(0, Ui.WRAP, 1, 0, 0, 8, 0));
        TextView b = Ui.button(act, act.getString(action), false, l);
        b.setBackground(Ui.ripple(null, 12));
        b.setTextColor(Ui.accent);
        row.addView(b);
        tips.addView(row, new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP));
    }

    private void fillApps() {
        List<InstalledApp> list = new ArrayList<>();
        for (String pkg : shown) list.add(new InstalledApp(pkg, Apps.label(act, pkg)));
        list.sort(Comparator.comparing(a -> a.label().toLowerCase(Locale.ROOT)));
        apps.removeAllViews();
        for (int i = 0; i < list.size(); i++) apps.addView(row(list.get(i), i < list.size() - 1));
        if (!list.isEmpty()) return;
        LinearLayout empty = Ui.column(act);
        empty.setBackgroundColor(Ui.surface);
        empty.setGravity(Gravity.CENTER_HORIZONTAL);
        empty.setPadding(Ui.dp(32), Ui.dp(28), Ui.dp(32), Ui.dp(36));
        empty.addView(Ui.label(act, act.getString(R.string.apps_empty_title), 16, Ui.text, Ui.MEDIUM));
        TextView body = Ui.label(act, act.getString(R.string.apps_empty_body), 14, Ui.muted, null);
        body.setGravity(Gravity.CENTER);
        empty.addView(body, Ui.lp(Ui.WRAP, Ui.WRAP, 0, 0, 8, 0, 0));
        apps.addView(empty, new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP));
    }

    private View row(InstalledApp app, boolean divider) {
        boolean installed = Apps.isInstalled(act, app.pkg());
        FrameLayout row = new FrameLayout(act);
        AppCell cell = new AppCell(act, 60);
        cell.set(app.pkg(), app.label(), act.getString(installed ? R.string.app_item_hint : R.string.app_not_installed), !installed, divider);
        if (installed) cell.setOnClickListener(v -> Apps.open(act, app.pkg()));
        cell.setOnLongClickListener(v -> {
            options(app, installed);
            return true;
        });
        row.addView(cell, new FrameLayout.LayoutParams(Ui.MATCH, Ui.WRAP));
        ImageView more = Ui.icon(act, R.drawable.ic_more, Ui.muted, act.getString(R.string.options_for, app.label()), v -> options(app, installed));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(Ui.dp(48), Ui.dp(48), Gravity.END | Gravity.CENTER_VERTICAL);
        p.rightMargin = Ui.dp(6);
        row.addView(more, p);
        return row;
    }

    private void options(InstalledApp app, boolean installed) {
        Sheet sheet = new Sheet(act, app.label());
        if (installed) option(sheet, R.string.add_to_home, R.drawable.ic_add, Ui.text, () -> Apps.pinShortcut(act, app));
        option(sheet, R.string.remove, R.drawable.ic_delete, Ui.red, () -> Apps.unprotect(act, app.pkg()));
        sheet.show();
    }

    private void option(Sheet sheet, int name, int icon, int color, Runnable work) {
        TextView t = Ui.label(act, act.getString(name), 16, color, null);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0);
        t.setCompoundDrawableTintList(ColorStateList.valueOf(color));
        t.setCompoundDrawablePadding(Ui.dp(20));
        t.setBackground(Ui.ripple(null, 12));
        t.setPadding(Ui.dp(4), 0, Ui.dp(4), 0);
        t.setOnClickListener(v -> {
            sheet.dismiss();
            work.run();
        });
        sheet.content.addView(t, Ui.fill(52, 0, 0, 0, 0));
    }
}
