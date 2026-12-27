package io.github.n3p_tun3.sidekick;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

/**
 * Runs while a protected app is open and restores everything once another app comes to the front.
 * It reads Usage Access instead of being an accessibility service itself, since that is what banking apps refuse.
 */
public final class WatchService extends Service {
    private static final String TAG = "Sidekick";
    private static final String CHANNEL = "guard";
    private static final String ACTION_WATCH = "watch", ACTION_RESTORE = "restore";
    private static final long POLL_MS = 1000, OPEN_TIMEOUT_MS = 20_000;
    private static final long OVERLAP_MS = 5_000, RESTART_LOOKBACK_MS = 3_600_000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable poll = this::check;
    private String target, front;
    private boolean seenTarget;
    private long startedAt, readUntil;

    static void start(Context c, String pkg) {
        c.startForegroundService(new Intent(c, WatchService.class).setAction(ACTION_WATCH).putExtra(LaunchActivity.EXTRA_PACKAGE, pkg));
    }

    static void stop(Context c) { c.stopService(new Intent(c, WatchService.class)); }

    @Override
    public IBinder onBind(Intent i) { return null; }

    @Override
    public int onStartCommand(Intent i, int flags, int id) {
        if (i == null || !ACTION_WATCH.equals(i.getAction())) {
            finish();
            return START_NOT_STICKY;
        }
        boolean restarted = (flags & START_FLAG_REDELIVERY) != 0;
        target = i.getStringExtra(LaunchActivity.EXTRA_PACKAGE);
        front = null;
        seenTarget = restarted;
        startedAt = SystemClock.elapsedRealtime();
        readUntil = System.currentTimeMillis() - (restarted ? RESTART_LOOKBACK_MS : 0);
        try {
            goForeground();
        } catch (IllegalStateException e) {
            Log.w(TAG, "not allowed to keep watching", e);
            finish();
            return START_NOT_STICKY;
        }
        handler.removeCallbacks(poll);
        if (Guard.hasUsageAccess(this)) handler.postDelayed(poll, POLL_MS);
        return START_REDELIVER_INTENT;
    }

    private void check() {
        readFront();
        if (target.equals(front)) seenTarget = true;
        boolean left = seenTarget && front != null && !target.equals(front);
        boolean neverOpened = !seenTarget && SystemClock.elapsedRealtime() - startedAt > OPEN_TIMEOUT_MS;
        if (left || neverOpened || !Guard.isHidden(this)) {
            Log.i(TAG, left ? "left " + target + " for " + front : "done with " + target);
            finish();
        } else {
            handler.postDelayed(poll, POLL_MS);
        }
    }

    /** Reads only what is new since the last poll. The overlap covers events Android files late. */
    @SuppressWarnings("deprecation")
    private void readFront() {
        long now = System.currentTimeMillis();
        UsageEvents events = getSystemService(UsageStatsManager.class).queryEvents(readUntil - OVERLAP_MS, now);
        readUntil = now;
        if (events == null) return;
        UsageEvents.Event e = new UsageEvents.Event();
        while (events.getNextEvent(e)) {
            if (e.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) front = e.getPackageName();
        }
    }

    private void finish() {
        handler.removeCallbacks(poll);
        Guard.restore(this);
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    private void goForeground() {
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, getString(R.string.notification_channel), NotificationManager.IMPORTANCE_LOW));
        String label = Apps.label(this, target);
        PendingIntent restore = PendingIntent.getService(this, 0, new Intent(this, WatchService.class).setAction(ACTION_RESTORE),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_mask)
                .setContentTitle(getString(R.string.notification_title, label))
                .setContentText(getString(Guard.hasUsageAccess(this) ? R.string.notification_auto : R.string.notification_manual, label))
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, getString(R.string.notification_restore), restore).build())
                .build();
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        else startForeground(1, n);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(poll);
        super.onDestroy();
    }
}
