package io.github.n3p_tun3.sidekick.ui;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.view.accessibility.AccessibilityManager;

import io.github.n3p_tun3.sidekick.Apps;
import io.github.n3p_tun3.sidekick.Guard;
import io.github.n3p_tun3.sidekick.GuardState;
import io.github.n3p_tun3.sidekick.MainActivity;
import io.github.n3p_tun3.sidekick.R;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.telegram.ui.Cells.TextCheckCell;

final class ServicesScreen extends Page {
    private record Service(String id, String label, String app) {}

    private final Map<Service, TextCheckCell> rows = new LinkedHashMap<>();
    private boolean closed;

    ServicesScreen(MainActivity act) { super(act, R.string.services_title, true); }

    @Override
    void fill() {
        Guard.setServicesSeen(act);
        Apps.WORK.execute(() -> {
            List<Service> found = query();
            act.runOnUiThread(() -> { if (!closed) show(found); });
        });
    }

    private List<Service> query() {
        PackageManager pm = act.getPackageManager();
        List<Service> out = new ArrayList<>();
        for (AccessibilityServiceInfo i : act.getSystemService(AccessibilityManager.class).getInstalledAccessibilityServiceList()) {
            ServiceInfo s = i.getResolveInfo().serviceInfo;
            if (Guard.isSystem(s.applicationInfo)) continue;
            out.add(new Service(s.packageName + "/" + s.name, i.getResolveInfo().loadLabel(pm).toString(), s.applicationInfo.loadLabel(pm).toString()));
        }
        out.sort(Comparator.comparing(s -> s.label().toLowerCase(Locale.ROOT)));
        return out;
    }

    private void show(List<Service> found) {
        if (found.isEmpty()) {
            info(act.getString(R.string.services_none));
            return;
        }
        header(R.string.services_header);
        Set<String> chosen = Guard.pausedServices(act);
        for (int i = 0; i < found.size(); i++) {
            Service s = found.get(i);
            rows.put(s, check(s.label(), detail(s, act.state()), chosen.contains(s.id()), i < found.size() - 1, on -> Guard.setPaused(act, s.id(), on)));
        }
        info(act.getString(R.string.services_info));
    }

    private String detail(Service s, GuardState state) {
        String status = act.getString(state.enabledServices().contains(s.id()) ? R.string.service_on : R.string.service_off);
        return s.app().equals(s.label()) ? status : s.app() + " · " + status;
    }

    @Override
    void onData(GuardState s, boolean animate) {
        int left = rows.size();
        for (Map.Entry<Service, TextCheckCell> e : rows.entrySet()) {
            TextCheckCell row = e.getValue();
            if (!row.isPressed()) row.setTextAndValueAndCheck(e.getKey().label(), detail(e.getKey(), s), row.isChecked(), true, --left > 0);
        }
    }

    @Override
    public void destroy() { closed = true; }
}
