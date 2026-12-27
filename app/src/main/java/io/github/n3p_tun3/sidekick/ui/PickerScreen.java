package io.github.n3p_tun3.sidekick.ui;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import io.github.n3p_tun3.sidekick.Apps;
import io.github.n3p_tun3.sidekick.Guard;
import io.github.n3p_tun3.sidekick.InstalledApp;
import io.github.n3p_tun3.sidekick.MainActivity;
import io.github.n3p_tun3.sidekick.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class PickerScreen extends Screen {
    private final Set<String> exclude;
    private final Adapter adapter = new Adapter();
    private List<InstalledApp> all = List.of(), shown = List.of();
    private String query = "";
    private TopBar bar;
    private RecyclerView list;
    private TextView empty;
    private boolean picked;

    PickerScreen(MainActivity act) {
        super(act);
        exclude = Guard.protectedPackages(act);
    }

    @Override
    View create() {
        bar = new TopBar(act, act.getString(R.string.pick_title), true);
        bar.action(R.drawable.ic_search, act.getString(R.string.search_apps), v -> bar.openSearch(act.getString(R.string.search_apps), this::search));
        list = new RecyclerView(act);
        list.setLayoutManager(new LinearLayoutManager(act));
        list.setAdapter(adapter);
        list.setHasFixedSize(true);
        list.setItemAnimator(null);
        list.setClipToPadding(false);
        list.setBackgroundColor(Ui.surface);
        FrameLayout frame = Page.shadowed(act, list);
        empty = Ui.label(act, act.getString(R.string.no_matches), 15, Ui.muted, null);
        empty.setVisibility(View.GONE);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(Ui.WRAP, Ui.WRAP, Gravity.CENTER_HORIZONTAL);
        p.topMargin = Ui.dp(56);
        frame.addView(empty, p);
        LinearLayout column = Ui.column(act);
        column.addView(bar, new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP));
        column.addView(frame, new LinearLayout.LayoutParams(Ui.MATCH, 0, 1));
        Apps.load(act, apps -> {
            all = apps;
            filter();
        });
        return column;
    }

    private void search(String s) {
        query = s.trim().toLowerCase(Locale.ROOT);
        filter();
        list.scrollToPosition(0);
    }

    private void filter() {
        List<InstalledApp> out = new ArrayList<>();
        for (InstalledApp a : all) {
            if (exclude.contains(a.pkg())) continue;
            if (query.isEmpty() || a.label().toLowerCase(Locale.ROOT).contains(query) || a.pkg().contains(query)) out.add(a);
        }
        shown = out;
        empty.setVisibility(out.isEmpty() && !all.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
    }

    private void pick(InstalledApp app) {
        if (picked) return;
        picked = true;
        Guard.setProtected(act, app.pkg(), true);
        act.back();
        act.snack(act.getString(R.string.added_snackbar, app.label()), act.getString(R.string.add_to_home), () -> Apps.pinShortcut(act, app));
    }

    @Override
    public void onInsets() {
        bar.insets();
        list.setPadding(0, 0, 0, Math.max(Ui.ime, Ui.navBottom) + Ui.dp(8));
    }

    @Override
    public boolean onBack() {
        if (!bar.searching()) return false;
        bar.closeSearch();
        return true;
    }

    private final class Adapter extends RecyclerView.Adapter<Holder> {
        @Override
        public Holder onCreateViewHolder(ViewGroup parent, int type) {
            AppCell cell = new AppCell(act, 21);
            cell.setLayoutParams(new RecyclerView.LayoutParams(Ui.MATCH, Ui.WRAP));
            Holder h = new Holder(cell);
            cell.setOnClickListener(v -> {
                int at = h.getBindingAdapterPosition();
                if (at >= 0) pick(shown.get(at));
            });
            return h;
        }

        @Override
        public void onBindViewHolder(Holder h, int at) {
            InstalledApp a = shown.get(at);
            h.cell.set(a.pkg(), a.label(), a.pkg(), false, at < shown.size() - 1);
        }

        @Override
        public int getItemCount() { return shown.size(); }
    }

    private static final class Holder extends RecyclerView.ViewHolder {
        final AppCell cell;

        Holder(AppCell cell) {
            super(cell);
            this.cell = cell;
        }
    }
}
