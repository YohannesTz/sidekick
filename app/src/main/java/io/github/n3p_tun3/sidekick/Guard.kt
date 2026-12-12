package io.github.n3p_tun3.sidekick

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.util.Log

/**
 * Turns developer options (and optionally USB debugging) off and back on,
 * and remembers what they were set to so they are restored exactly.
 *
 * All state lives in SharedPreferences, so it survives the app being killed.
 */
object Guard {
    private const val TAG = "Sidekick"
    private const val PREFS = "guard"
    private const val KEY_PROTECTED = "protected_packages"
    private const val KEY_TOGGLE_ADB = "toggle_adb"
    private const val KEY_SETUP_DONE = "setup_done"
    private const val KEY_HIDDEN = "hidden"
    private const val KEY_HIDDEN_FOR = "hidden_for"
    private const val KEY_SAVED_DEV = "saved_dev"
    private const val KEY_SAVED_ADB = "saved_adb"

    private const val DEV = Settings.Global.DEVELOPMENT_SETTINGS_ENABLED
    private const val ADB = Settings.Global.ADB_ENABLED

    val devUri: Uri = Settings.Global.getUriFor(DEV)
    val adbUri: Uri = Settings.Global.getUriFor(ADB)

    fun prefs(ctx: Context): SharedPreferences =
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ---- User choices ----

    fun protectedPackages(ctx: Context): Set<String> =
        prefs(ctx).getStringSet(KEY_PROTECTED, emptySet())!!.toSet()

    fun setProtected(ctx: Context, pkg: String, value: Boolean) {
        val set = protectedPackages(ctx).toMutableSet()
        if (value) set.add(pkg) else set.remove(pkg)
        prefs(ctx).edit().putStringSet(KEY_PROTECTED, set).apply()
    }

    fun toggleAdb(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_TOGGLE_ADB, true)

    fun setToggleAdb(ctx: Context, value: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_TOGGLE_ADB, value).apply()
    }

    fun setupDone(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_SETUP_DONE, false)

    fun setSetupDone(ctx: Context, value: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_SETUP_DONE, value).apply()
    }

    fun isHidden(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_HIDDEN, false)

    /** Package of the app developer options were turned off for, if any. */
    fun hiddenFor(ctx: Context): String? =
        if (isHidden(ctx)) prefs(ctx).getString(KEY_HIDDEN_FOR, null) else null

    // ---- Permissions ----

    fun hasPermission(ctx: Context): Boolean =
        ctx.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun hasUsageAccess(ctx: Context): Boolean {
        val ops = ctx.getSystemService(AppOpsManager::class.java)
        val mode = if (Build.VERSION.SDK_INT >= 29) {
            ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        } else {
            @Suppress("DEPRECATION")
            ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun devOptionsOn(ctx: Context): Boolean = read(ctx, DEV) == 1
    fun adbOn(ctx: Context): Boolean = read(ctx, ADB) == 1

    // ---- Switching ----

    /** Turn developer options off, remembering the current values. */
    @Synchronized
    fun hide(ctx: Context, forPackage: String? = null) {
        if (!hasPermission(ctx)) return
        if (isHidden(ctx)) {
            // Already off; just note which app it's for now.
            prefs(ctx).edit().putString(KEY_HIDDEN_FOR, forPackage).apply()
            return
        }
        val dev = read(ctx, DEV)
        val adb = read(ctx, ADB)
        val adbToo = toggleAdb(ctx)
        // Save first, so a crash mid-way can still be undone.
        prefs(ctx).edit()
            .putBoolean(KEY_HIDDEN, true)
            .putString(KEY_HIDDEN_FOR, forPackage)
            .putInt(KEY_SAVED_DEV, dev)
            .putInt(KEY_SAVED_ADB, if (adbToo) adb else -1)
            .commit()
        if (adbToo && adb != 0) write(ctx, ADB, 0)
        if (dev != 0) write(ctx, DEV, 0)
        Log.i(TAG, "hidden for $forPackage (dev was $dev, adb was $adb)")
    }

    /** Put developer options back the way they were before [hide]. */
    @Synchronized
    fun restore(ctx: Context) {
        if (!isHidden(ctx) || !hasPermission(ctx)) return
        val p = prefs(ctx)
        val dev = p.getInt(KEY_SAVED_DEV, 0)
        val adb = p.getInt(KEY_SAVED_ADB, -1)
        if (dev != 0) write(ctx, DEV, dev)
        if (adb > 0) write(ctx, ADB, adb)
        p.edit().putBoolean(KEY_HIDDEN, false).remove(KEY_HIDDEN_FOR).commit()
        Log.i(TAG, "restored (dev=$dev, adb=$adb)")
    }

    /** Manual switch: off if on, otherwise back on. */
    @Synchronized
    fun toggle(ctx: Context) {
        when {
            devOptionsOn(ctx) -> hide(ctx)
            isHidden(ctx) -> restore(ctx)
            else -> write(ctx, DEV, 1)
        }
    }

    private fun read(ctx: Context, key: String): Int =
        Settings.Global.getInt(ctx.contentResolver, key, 0)

    private fun write(ctx: Context, key: String, value: Int) {
        try {
            Settings.Global.putInt(ctx.contentResolver, key, value)
        } catch (e: SecurityException) {
            Log.e(TAG, "No WRITE_SECURE_SETTINGS permission", e)
        }
    }
}
