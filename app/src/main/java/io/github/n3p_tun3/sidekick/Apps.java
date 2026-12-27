package io.github.n3p_tun3.sidekick;

import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.LruCache;
import android.widget.Toast;

import androidx.annotation.RequiresApi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class Apps {
    public static final ExecutorService WORK = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> ICONS = new LruCache<>(200);
    private static final int SHORTCUT_ICON = 144;
    private static volatile List<InstalledApp> cache;

    public static Bitmap cachedIcon(String pkg) { return ICONS.get(pkg); }

    public static void loadIcon(Context c, String pkg, int size, Consumer<Bitmap> done) {
        PackageManager pm = c.getApplicationContext().getPackageManager();
        WORK.execute(() -> {
            Bitmap b;
            try {
                // Hardware bitmaps are uploaded to the GPU here rather than on the first frame that draws them.
                b = draw(pm.getApplicationIcon(pkg), size).copy(Bitmap.Config.HARDWARE, false);
            } catch (Exception e) {
                return;
            }
            if (b == null) return;
            ICONS.put(pkg, b);
            MAIN.post(() -> done.accept(b));
        });
    }

    /** Every app with a launcher icon except Sidekick, by name. Hands over the last list at once, then a fresh one if it differs. */
    public static void load(Context c, Consumer<List<InstalledApp>> done) {
        Context app = c.getApplicationContext();
        List<InstalledApp> known = cache;
        if (known != null) done.accept(known);
        WORK.execute(() -> {
            List<InstalledApp> fresh = query(app);
            if (fresh.equals(known)) return;
            cache = fresh;
            MAIN.post(() -> done.accept(fresh));
        });
    }

    private static List<InstalledApp> query(Context c) {
        PackageManager pm = c.getPackageManager();
        Set<String> seen = new HashSet<>();
        seen.add(c.getPackageName());
        List<InstalledApp> out = new ArrayList<>();
        for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
            ApplicationInfo a = r.activityInfo.applicationInfo;
            if (seen.add(a.packageName)) out.add(new InstalledApp(a.packageName, a.loadLabel(pm).toString()));
        }
        out.sort(Comparator.comparing(a -> a.label().toLowerCase(Locale.ROOT)));
        return out;
    }

    public static boolean isInstalled(Context c, String pkg) { return c.getPackageManager().getLaunchIntentForPackage(pkg) != null; }

    public static String label(Context c, String pkg) {
        try {
            PackageManager pm = c.getPackageManager();
            return pm.getApplicationInfo(pkg, 0).loadLabel(pm).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return pkg;
        }
    }

    private static Intent launchIntent(Context c, String pkg) {
        return new Intent(c, LaunchActivity.class).setAction(Intent.ACTION_VIEW)
                .putExtra(LaunchActivity.EXTRA_PACKAGE, pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    public static void open(Context c, String pkg) { c.startActivity(launchIntent(c, pkg)); }

    private static String shortcutId(String pkg) { return "protected:" + pkg; }

    public static void pinShortcut(Context c, InstalledApp app) {
        ShortcutManager sm = c.getSystemService(ShortcutManager.class);
        if (!sm.isRequestPinShortcutSupported()) {
            Toast.makeText(c, R.string.shortcut_unsupported, Toast.LENGTH_LONG).show();
            return;
        }
        Icon icon;
        try {
            icon = Icon.createWithBitmap(draw(c.getPackageManager().getApplicationIcon(app.pkg()), SHORTCUT_ICON));
        } catch (PackageManager.NameNotFoundException e) {
            icon = Icon.createWithResource(c, R.mipmap.ic_launcher);
        }
        sm.requestPinShortcut(new ShortcutInfo.Builder(c, shortcutId(app.pkg())).setShortLabel(app.label()).setIcon(icon)
                .setIntent(launchIntent(c, app.pkg())).build(), null);
    }

    public static void unprotect(Context c, String pkg) {
        Guard.setProtected(c, pkg, false);
        c.getSystemService(ShortcutManager.class).disableShortcuts(List.of(shortcutId(pkg)), c.getString(R.string.shortcut_removed));
    }

    public static void openUsageAccessSettings(Context c) { c.startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)); }

    public static void openUrl(Context c, String url) { c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }

    @RequiresApi(33)
    public static void requestTile(Context c) {
        c.getSystemService(StatusBarManager.class).requestAddTileService(new ComponentName(c, DevTileService.class),
                c.getString(R.string.tile_label), Icon.createWithResource(c, R.drawable.ic_mask), c.getMainExecutor(), r -> {});
    }

    private static Bitmap draw(Drawable d, int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        d.setBounds(0, 0, size, size);
        d.draw(new Canvas(b));
        return b;
    }

    private Apps() {}
}
