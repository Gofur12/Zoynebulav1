package zoyynebula.optimization;

import net.minecraft.client.MinecraftClient;
import zoyynebula.config.UIConfigManager;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;

/**
 * Real runtime statistics only (nothing hardcoded).
 *  - FPS comes from MinecraftClient.getCurrentFps(), sampled every client tick (20 Hz). Minecraft
 *    refreshes that value about once per second, so "Minimum" means the lowest 1-second FPS reading
 *    in the last 30 s, and Frame Time is derived as 1000 / FPS.
 *  - Memory comes from java.lang.Runtime, sampled once per second into a ring buffer for the graph.
 *  - GC data comes from the JVM's GarbageCollectorMXBeans.
 * Sampling is skipped when Frame Time Monitoring is switched off.
 */
public final class PerformanceMonitor {
    private static final int FPS_WINDOW = 600; // 30 s of ticks
    public static final int MEM_SAMPLES = 120;  // 2 min of 1 s samples

    private static final float[] fpsRing = new float[FPS_WINDOW];
    private static int fpsCount = 0, fpsHead = 0;
    private static int currentFps = 0;

    private static final float[] memRing = new float[MEM_SAMPLES]; // used MB
    private static int memCount = 0, memHead = 0;
    private static int tickCounter = 0;

    private static final List<GarbageCollectorMXBean> GC = ManagementFactory.getGarbageCollectorMXBeans();

    private PerformanceMonitor() {}

    public static void tick(MinecraftClient mc) {
        if (!UIConfigManager.get().frameTimeMonitoring) return;
        currentFps = mc.getCurrentFps();
        fpsRing[fpsHead] = currentFps;
        fpsHead = (fpsHead + 1) % FPS_WINDOW;
        if (fpsCount < FPS_WINDOW) fpsCount++;

        if (++tickCounter >= 20) {
            tickCounter = 0;
            memRing[memHead] = usedMb();
            memHead = (memHead + 1) % MEM_SAMPLES;
            if (memCount < MEM_SAMPLES) memCount++;
        }
    }

    public static boolean active() {
        return UIConfigManager.get().frameTimeMonitoring;
    }

    // ---- FPS
    public static int fps() { return currentFps; }

    public static float averageFps() {
        if (fpsCount == 0) return 0;
        float sum = 0;
        for (int i = 0; i < fpsCount; i++) sum += fpsRing[i];
        return sum / fpsCount;
    }

    public static float minFps() {
        float min = Float.MAX_VALUE;
        for (int i = 0; i < fpsCount; i++) if (fpsRing[i] > 0 && fpsRing[i] < min) min = fpsRing[i];
        return min == Float.MAX_VALUE ? 0 : min;
    }

    public static float frameTimeMs() {
        return currentFps > 0 ? 1000f / currentFps : 0;
    }

    // ---- Memory (MB)
    public static float usedMb() {
        Runtime r = Runtime.getRuntime();
        return (r.totalMemory() - r.freeMemory()) / 1048576f;
    }

    public static float allocatedMb() { return Runtime.getRuntime().totalMemory() / 1048576f; }

    public static float maxMb() { return Runtime.getRuntime().maxMemory() / 1048576f; }

    /** Used / max heap, 0..1. */
    public static float usageFraction() { return usedMb() / maxMb(); }

    /** Copies the memory history (oldest first) into out; returns how many samples are valid. */
    public static int memoryHistory(float[] out) {
        int n = Math.min(memCount, out.length);
        int start = (memHead - memCount + MEM_SAMPLES) % MEM_SAMPLES;
        for (int i = 0; i < n; i++) out[i] = memRing[(start + i) % MEM_SAMPLES];
        return n;
    }

    public static String memoryWarning() {
        float f = usageFraction();
        if (f >= 0.90f) return "Critical: heap is over 90% full. Lower render distance or raise -Xmx.";
        if (f >= 0.80f) return "High memory use (over 80% of max heap).";
        return null;
    }

    // ---- GC
    public static List<GarbageCollectorMXBean> gcBeans() { return GC; }

    public static long totalGcCount() {
        long n = 0;
        for (GarbageCollectorMXBean b : GC) if (b.getCollectionCount() > 0) n += b.getCollectionCount();
        return n;
    }

    public static long totalGcTimeMs() {
        long n = 0;
        for (GarbageCollectorMXBean b : GC) if (b.getCollectionTime() > 0) n += b.getCollectionTime();
        return n;
    }
}
