package io.github.n3p_tun3.sidekick;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.Toast;

import io.github.n3p_tun3.sidekick.ui.HomeScreen;
import io.github.n3p_tun3.sidekick.ui.Motion;
import io.github.n3p_tun3.sidekick.ui.NavStack;
import io.github.n3p_tun3.sidekick.ui.Screen;
import io.github.n3p_tun3.sidekick.ui.SetupScreen;
import io.github.n3p_tun3.sidekick.ui.Sheet;
import io.github.n3p_tun3.sidekick.ui.Snack;
import io.github.n3p_tun3.sidekick.ui.Ui;

import java.util.ArrayList;
import java.util.List;

public final class MainActivity extends Activity {
    private static final long SETUP_POLL_MS = 1500;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<Sheet> sheets = new ArrayList<>();
    private final Runnable refresh = this::refresh;
    private final Runnable setupPoll = this::pollSetup;
    private final SharedPreferences.OnSharedPreferenceChangeListener prefsListener = (p, key) -> refreshSoon();
    private final ContentObserver settingsObserver = new ContentObserver(handler) {
        @Override
        public void onChange(boolean self) { refreshSoon(); }
    };
    private GuardState state;
    private FrameLayout root;
    private NavStack nav;
    private HomeScreen home;
    private Screen setup;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        Motion.refresh(this);
        Ui.applyTheme(this);
        state = GuardState.read(this);
        root = new FrameLayout(this);
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        root.setOnApplyWindowInsetsListener((v, i) -> insets(i));
        build();
        setContentView(root);
        for (Uri u : Guard.WATCHED) getContentResolver().registerContentObserver(u, false, settingsObserver);
        Guard.prefs(this).registerOnSharedPreferenceChangeListener(prefsListener);
    }

    @SuppressWarnings("deprecation")
    private WindowInsets insets(WindowInsets i) {
        if (Build.VERSION.SDK_INT >= 30) {
            Insets bars = i.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            Ui.top = bars.top;
            Ui.navBottom = bars.bottom;
            Ui.ime = i.getInsets(WindowInsets.Type.ime()).bottom;
            root.setPadding(bars.left, 0, bars.right, 0);
        } else {
            Ui.top = i.getSystemWindowInsetTop();
            Ui.navBottom = i.getStableInsetBottom();
            Ui.ime = i.getSystemWindowInsetBottom() > Ui.navBottom ? i.getSystemWindowInsetBottom() : 0;
        }
        nav.insets();
        if (setup != null) setup.onInsets();
        for (Sheet s : sheets) s.insets();
        return i;
    }

    @SuppressWarnings("deprecation")
    private void build() {
        nav = new NavStack(this);
        nav.push(home = new HomeScreen(this));
        root.addView(nav, 0, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        root.setBackgroundColor(Ui.bg);
        setup = null;
        if (!state.hasPermission() || !state.setupDone()) showSetup();
        int light = Ui.dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        getWindow().getDecorView().setSystemUiVisibility(light | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Motion.refresh(this);
        refresh();
        home.recheckApps();
        if (setup != null) pollSetup(); else askForNotifications();
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(setupPoll);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        getContentResolver().unregisterContentObserver(settingsObserver);
        Guard.prefs(this).unregisterOnSharedPreferenceChangeListener(prefsListener);
        nav.destroy();
        super.onDestroy();
    }

    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        boolean was = Ui.dark;
        Ui.applyTheme(this);
        if (was == Ui.dark) return;
        nav.destroy();
        sheets.clear();
        root.removeAllViews();
        build();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (setup == null) {
            if (!sheets.isEmpty()) {
                sheets.get(sheets.size() - 1).dismiss();
                return;
            }
            if (nav.current().onBack() || nav.pop()) return;
        }
        super.onBackPressed();
    }

    public GuardState state() { return state; }

    /** One switch changes several settings at once; this folds them into a single update. */
    private void refreshSoon() {
        handler.removeCallbacks(refresh);
        handler.post(refresh);
    }

    private void refresh() {
        GuardState now = GuardState.read(this);
        if (now.equals(state)) return;
        state = now;
        nav.data(now);
        if (setup != null) setup.data(now);
        else if (!now.hasPermission()) showSetup();
    }

    public void showSetup() {
        if (setup != null) return;
        setup = new SetupScreen(this);
        root.addView(setup.view(), new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        handler.removeCallbacks(setupPoll);
        handler.postDelayed(setupPoll, SETUP_POLL_MS);
    }

    public void finishSetup() {
        if (setup == null || !state.hasPermission()) return;
        Guard.setSetupDone(this, true);
        handler.removeCallbacks(setupPoll);
        View done = setup.view();
        setup = null;
        done.animate().alpha(0).setDuration(Motion.ms(220)).withLayer().withEndAction(() -> root.removeView(done));
        nav.current().flush();
        askForNotifications();
    }

    private void pollSetup() {
        handler.removeCallbacks(setupPoll);
        refresh();
        if (setup != null) handler.postDelayed(setupPoll, SETUP_POLL_MS);
    }

    private void askForNotifications() {
        if (Build.VERSION.SDK_INT < 33 || Guard.prefs(this).getBoolean("asked_notifications", false)) return;
        Guard.prefs(this).edit().putBoolean("asked_notifications", true).apply();
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 0);
        }
    }

    public void push(Screen s) { nav.push(s); }
    public void back() { nav.pop(); }
    public void snack(String text, String action, Runnable work) { Snack.show(root, text, action, work); }

    public void copy(String s) {
        getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), s));
        if (Build.VERSION.SDK_INT < 33) Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
    }

    public void addSheet(Sheet s) {
        sheets.add(s);
        root.addView(s, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
    }

    public void removeSheet(Sheet s) {
        sheets.remove(s);
        root.post(() -> root.removeView(s));
    }
}
