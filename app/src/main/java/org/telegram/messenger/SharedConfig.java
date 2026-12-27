/*
 * This is the source code of Telegram for Android v. 5.x.x.
 * It is licensed under GNU GPL v. 2 or later. See LICENSES/GPL-2.0.txt.
 *
 * Copyright Nikolai Kudashov, 2013-2018.
 *
 * Only the device performance class is kept. Its rules are unchanged; the manual override was added.
 */
package org.telegram.messenger;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import java.io.RandomAccessFile;
import java.util.Locale;

public final class SharedConfig {
    public final static int PERFORMANCE_CLASS_LOW = 0;
    public final static int PERFORMANCE_CLASS_AVERAGE = 1;
    public final static int PERFORMANCE_CLASS_HIGH = 2;

    public static boolean useThreeLinesLayout = false;

    private static int devicePerformanceClass = -1;
    private static int override = -1;
    private static Context context;

    /** @param forced one of the classes above, or -1 to detect */
    public static void init(Context c, int forced) {
        context = c.getApplicationContext();
        override = forced;
    }

    public static int getDevicePerformanceClass() { return override >= 0 ? override : detectedPerformanceClass(); }

    public static int detectedPerformanceClass() {
        if (devicePerformanceClass == -1) {
            int androidVersion = Build.VERSION.SDK_INT;
            int cpuCount = Runtime.getRuntime().availableProcessors();
            int memoryClass = ((ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryClass();
            int totalCpuFreq = 0;
            int freqResolved = 0;
            for (int i = 0; i < cpuCount; i++) {
                try (RandomAccessFile reader = new RandomAccessFile(String.format(Locale.ENGLISH, "/sys/devices/system/cpu/cpu%d/cpufreq/cpuinfo_max_freq", i), "r")) {
                    String line = reader.readLine();
                    if (line != null) {
                        totalCpuFreq += Integer.parseInt(line.trim()) / 1000;
                        freqResolved++;
                    }
                } catch (Throwable ignore) {}
            }
            int maxCpuFreq = freqResolved == 0 ? -1 : (int) Math.ceil(totalCpuFreq / (float) freqResolved);

            if (androidVersion < 21 || cpuCount <= 2 || memoryClass <= 100 || cpuCount <= 4 && maxCpuFreq != -1 && maxCpuFreq <= 1250 || cpuCount <= 4 && maxCpuFreq <= 1600 && memoryClass <= 128 && androidVersion <= 21 || cpuCount <= 4 && maxCpuFreq <= 1300 && memoryClass <= 128 && androidVersion <= 24) {
                devicePerformanceClass = PERFORMANCE_CLASS_LOW;
            } else if (cpuCount < 8 || memoryClass <= 160 || maxCpuFreq != -1 && maxCpuFreq <= 2050 || maxCpuFreq == -1 && cpuCount == 8 && androidVersion <= 23) {
                devicePerformanceClass = PERFORMANCE_CLASS_AVERAGE;
            } else {
                devicePerformanceClass = PERFORMANCE_CLASS_HIGH;
            }
            Log.d("SharedConfig", "device performance info selected_class = " + devicePerformanceClass + " (cpu_count = " + cpuCount + ", freq = " + maxCpuFreq + ", memoryClass = " + memoryClass + ", android version " + androidVersion + ")");
        }
        return devicePerformanceClass;
    }

    private SharedConfig() {}
}
