package io.github.n3p_tun3.sidekick

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.net.Uri
import android.provider.Settings
import android.util.LruCache
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledApp(val pkg: String, val label: String)

/** Installed apps, launching through Sidekick, and home screen / Quick Settings shortcuts. */
object Apps {
    @Volatile
    private var cache: List<InstalledApp>? = null

    /** Icons are loaded one by one as rows appear; labels alone load fast. */
    private val icons = LruCache<String, ImageBitmap>(200)

    fun cachedIcon(pkg: String): ImageBitmap? = icons.get(pkg)

    suspend fun icon(ctx: Context, pkg: String): ImageBitmap? {
        icons.get(pkg)?.let { return it }
        return withContext(Dispatchers.IO) {
            try {
                toBitmap(ctx.packageManager.getApplicationIcon(pkg)).asImageBitmap()
            } catch (e: Exception) {
                null
            }
        }?.also { icons.put(pkg, it) }
    }

    /** Every app with a launcher icon, except Sidekick. Cached after the first call. */
    suspend fun load(ctx: Context, refresh: Boolean = false): List<InstalledApp> {
        if (!refresh) cache?.let { return it }
        return withContext(Dispatchers.IO) {
            val pm = ctx.packageManager
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(launcher, 0)
                .map { it.activityInfo.applicationInfo }
                .distinctBy { it.packageName }
                .filter { it.packageName != ctx.packageName }
                .map { InstalledApp(it.packageName, it.loadLabel(pm).toString()) }
                .sortedBy { it.label.lowercase() }
        }.also { cache = it }
    }

    fun label(ctx: Context, pkg: String): String = try {
        ctx.packageManager.getApplicationInfo(pkg, 0).loadLabel(ctx.packageManager).toString()
    } catch (e: Exception) {
        pkg
    }

    private fun launchIntent(ctx: Context, pkg: String) =
        Intent(ctx, LaunchActivity::class.java)
            .setAction(Intent.ACTION_VIEW)
            .putExtra(LaunchActivity.EXTRA_PACKAGE, pkg)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** Open [pkg] with developer options turned off first. */
    fun open(ctx: Context, pkg: String) = ctx.startActivity(launchIntent(ctx, pkg))

    private fun shortcutId(pkg: String) = "protected:$pkg"

    fun pinShortcut(ctx: Context, app: InstalledApp) {
        val sm = ctx.getSystemService(ShortcutManager::class.java)
        if (!sm.isRequestPinShortcutSupported) {
            Toast.makeText(ctx, R.string.shortcut_unsupported, Toast.LENGTH_LONG).show()
            return
        }
        val icon = try {
            Icon.createWithBitmap(toBitmap(ctx.packageManager.getApplicationIcon(app.pkg)))
        } catch (e: Exception) {
            Icon.createWithResource(ctx, R.mipmap.ic_launcher)
        }
        val info = ShortcutInfo.Builder(ctx, shortcutId(app.pkg))
            .setShortLabel(app.label)
            .setIcon(icon)
            .setIntent(launchIntent(ctx, app.pkg))
            .build()
        sm.requestPinShortcut(info, null)
    }

    /** Stop protecting [pkg] and grey out any home screen shortcut for it. */
    fun unprotect(ctx: Context, pkg: String) {
        Guard.setProtected(ctx, pkg, false)
        ctx.getSystemService(ShortcutManager::class.java)
            .disableShortcuts(listOf(shortcutId(pkg)), ctx.getString(R.string.shortcut_removed))
    }

    fun openUsageAccessSettings(ctx: Context) =
        ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))

    fun openUrl(ctx: Context, url: String) =
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    @RequiresApi(33)
    fun requestTile(ctx: Context) {
        ctx.getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(ctx, DevTileService::class.java),
            ctx.getString(R.string.tile_label),
            Icon.createWithResource(ctx, R.drawable.ic_mask),
            ctx.mainExecutor,
        ) {}
    }

    private fun toBitmap(d: Drawable): Bitmap {
        val size = 144
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        d.setBounds(0, 0, size, size)
        d.draw(Canvas(bmp))
        return bmp
    }
}
