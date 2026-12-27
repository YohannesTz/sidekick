package io.github.n3p_tun3.sidekick.ui;

import android.content.pm.PackageManager;
import android.os.Build;

import io.github.n3p_tun3.sidekick.Apps;
import io.github.n3p_tun3.sidekick.Guard;
import io.github.n3p_tun3.sidekick.GuardState;
import io.github.n3p_tun3.sidekick.MainActivity;
import io.github.n3p_tun3.sidekick.R;

import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Cells.TextSettingsCell;

final class SettingsScreen extends Page {
    private TextSettingsCell services, auto;
    private TextInfoPrivacyCell autoInfo;

    SettingsScreen(MainActivity act) { super(act, R.string.settings, true); }

    @Override
    void fill() {
        header(R.string.settings_while_open);
        check(act.getString(R.string.settings_usb_title), act.getString(R.string.settings_usb_body), Guard.toggleAdb(act), true, on -> Guard.setToggleAdb(act, on));
        services = cell(R.string.services_title, "", false, v -> act.push(new ServicesScreen(act)));
        info(act.getString(R.string.settings_services_info));

        auto = cell(R.string.settings_auto_title, "", false, v -> Apps.openUsageAccessSettings(act));
        autoInfo = info("");

        boolean canAdd = Build.VERSION.SDK_INT >= 33;
        cell(R.string.settings_tile_title, canAdd ? act.getString(R.string.settings_tile_add) : "", false, canAdd ? v -> Apps.requestTile(act) : null);
        info(act.getString(canAdd ? R.string.settings_tile_body : R.string.settings_tile_manual));

        cell(R.string.settings_setup, "", true, v -> act.showSetup());
        cell(R.string.settings_source, "", false, v -> Apps.openUrl(act, act.getString(R.string.source_url)));
        info(act.getString(R.string.settings_about, version()));
    }

    private String version() {
        try {
            return act.getPackageManager().getPackageInfo(act.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    @Override
    void onData(GuardState s, boolean animate) {
        int n = s.pausedServices().size();
        services.setTextAndValue(act.getString(R.string.services_title), n == 0 ? act.getString(R.string.none) : String.valueOf(n), animate, false);
        auto.setTextAndValue(act.getString(R.string.settings_auto_title), act.getString(s.hasUsageAccess() ? R.string.on : R.string.allow), animate, false);
        autoInfo.setText(act.getString(s.hasUsageAccess() ? R.string.settings_auto_on : R.string.settings_auto_off));
    }
}
