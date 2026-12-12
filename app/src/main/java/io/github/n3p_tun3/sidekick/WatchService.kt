package io.github.n3p_tun3.sidekick

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log

/**
 * Runs while a guarded app is open. Once that app has been in front and then
 * another app comes to the front, developer options are restored.
 *
 * Uses Usage Access (screen-time data) instead of an accessibility service,
 * because banking apps refuse to run next to unknown accessibility services.
 * Without Usage Access, the notification's button restores them by hand.
 */
class WatchService : Service() {

    companion object {
        private const val TAG = "Sidekick"
        private const val CHANNEL = "guard"
        private const val NOTIF_ID = 1
        private const val ACTION_WATCH = "watch"
        private const val ACTION_RESTORE = "restore"
        private const val POLL_MS = 1000L
        /** Give up waiting for the app to open after this long. */
        private const val OPEN_TIMEOUT_MS = 20_000L

        fun start(ctx: Context, pkg: String) {
            val i = Intent(ctx, WatchService::class.java)
                .setAction(ACTION_WATCH)
                .putExtra(LaunchActivity.EXTRA_PACKAGE, pkg)
            ctx.startForegroundService(i)
        }

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, WatchService::class.java))
        }
    }

    private val handler = Handler(Looper.getMainLooper())
    private var target: String? = null
    private var seenTarget = false
    private var startedAt = 0L

    private val poll = object : Runnable {
        override fun run() {
            check()
            handler.postDelayed(this, POLL_MS)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_RESTORE) {
            finish()
            return START_NOT_STICKY
        }

        target = intent?.getStringExtra(LaunchActivity.EXTRA_PACKAGE)
        seenTarget = false
        startedAt = System.currentTimeMillis()
        goForeground()

        handler.removeCallbacks(poll)
        if (Guard.hasUsageAccess(this)) handler.postDelayed(poll, POLL_MS)
        return START_NOT_STICKY
    }

    private fun check() {
        val pkg = target ?: return finish()
        // Turned back on some other way (tile, settings): nothing left to do.
        if (!Guard.isHidden(this)) return finish()

        val front = foregroundPackage()
        if (front == pkg) {
            seenTarget = true
        } else if (seenTarget && front != null) {
            Log.i(TAG, "left $pkg for $front")
            finish()
        } else if (!seenTarget && System.currentTimeMillis() - startedAt > OPEN_TIMEOUT_MS) {
            Log.i(TAG, "$pkg never opened")
            finish()
        }
    }

    /** The package of the most recent activity to come to the front, or null if unknown. */
    private fun foregroundPackage(): String? {
        val usm = getSystemService(UsageStatsManager::class.java)
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - 60_000, now)
        val e = UsageEvents.Event()
        var latest: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            // MOVE_TO_FOREGROUND == ACTIVITY_RESUMED (1)
            @Suppress("DEPRECATION")
            if (e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) latest = e.packageName
        }
        return latest
    }

    private fun finish() {
        Guard.restore(this)
        handler.removeCallbacks(poll)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun goForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Developer options hidden", NotificationManager.IMPORTANCE_LOW)
        )

        val label = target?.let {
            try {
                packageManager.getApplicationInfo(it, 0).loadLabel(packageManager).toString()
            } catch (e: Exception) { it }
        } ?: "the app"

        val restore = PendingIntent.getService(
            this, 0,
            Intent(this, WatchService::class.java).setAction(ACTION_RESTORE),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val text = if (Guard.hasUsageAccess(this))
            "They come back on when you leave $label."
        else
            "Tap \"Turn back on\" when you're done with $label."

        val notif = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_mask)
            .setContentTitle("Developer options off")
            .setContentText(text)
            .setOngoing(true)
            .addAction(Notification.Action.Builder(null, "Turn back on", restore).build())
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, notif)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(poll)
        super.onDestroy()
    }
}
