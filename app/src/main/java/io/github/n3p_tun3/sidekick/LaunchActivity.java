package io.github.n3p_tun3.sidekick;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

/** Invisible stop between a shortcut and the real app: everything is switched off before the app starts. */
public final class LaunchActivity extends Activity {
    static final String EXTRA_PACKAGE = "target_package";
    private static final long STOP_TIMEOUT_MS = 2000;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        String pkg = getIntent().getStringExtra(EXTRA_PACKAGE);
        Intent launch = pkg == null ? null : getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch == null) {
            Toast.makeText(this, R.string.launch_missing, Toast.LENGTH_SHORT).show();
            finish();
        } else if (!Guard.hasPermission(this)) {
            Toast.makeText(this, R.string.launch_no_permission, Toast.LENGTH_LONG).show();
            finish();
        } else {
            Guard.hide(this, pkg);
            WatchService.start(this, pkg);
            openWhenReady(launch, SystemClock.uptimeMillis() + STOP_TIMEOUT_MS);
        }
    }

    private void openWhenReady(Intent launch, long deadline) {
        if (!Guard.pausedServicesStopped(this) && SystemClock.uptimeMillis() < deadline) {
            handler.postDelayed(() -> openWhenReady(launch, deadline), 30);
            return;
        }
        startActivity(launch);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
