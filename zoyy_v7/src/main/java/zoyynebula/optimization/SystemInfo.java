package zoyynebula.optimization;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.util.ArrayList;
import java.util.List;

/** Hardware/runtime facts the JVM can actually provide. Anything unavailable returns null / negative. */
public final class SystemInfo {
    private SystemInfo() {}

    public static int logicalProcessors() {
        return Runtime.getRuntime().availableProcessors();
    }

    public static String osDescription() {
        OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
        return os.getName() + " " + os.getVersion() + " (" + os.getArch() + ")";
    }

    /** CPU brand string if the OS exposes it (Windows sets PROCESSOR_IDENTIFIER); otherwise null. */
    public static String cpuName() {
        String id = System.getenv("PROCESSOR_IDENTIFIER");
        return (id == null || id.isBlank()) ? null : id;
    }

    public static String javaDescription() {
        return System.getProperty("java.vm.name") + " " + System.getProperty("java.version")
                + " (" + System.getProperty("java.vendor") + ")";
    }

    /** JVM process CPU load 0..1, or -1 if the platform does not report it. */
    public static double processCpuLoad() {
        try {
            if (ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean sun) {
                return sun.getProcessCpuLoad();
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    /** System load average over 1 min (not available on Windows -> negative). */
    public static double loadAverage() {
        return ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage();
    }

    public static long jvmUptimeSeconds() {
        return ManagementFactory.getRuntimeMXBean().getUptime() / 1000;
    }

    public static int liveThreads() {
        return ManagementFactory.getThreadMXBean().getThreadCount();
    }

    /** Background workload summary line. */
    public static String workloadSummary() {
        double load = processCpuLoad();
        String cpu = load < 0 ? "CPU load unavailable" : String.format("Game process CPU: %.0f%%", load * 100);
        return cpu + " | " + liveThreads() + " JVM threads";
    }

    public static List<String> warnings() {
        List<String> w = new ArrayList<>();
        if (logicalProcessors() <= 2) w.add("Only " + logicalProcessors() + " logical processors: expect low FPS at high render distance.");
        String mem = PerformanceMonitor.memoryWarning();
        if (mem != null) w.add(mem);
        if (PerformanceMonitor.active() && PerformanceMonitor.averageFps() > 0 && PerformanceMonitor.averageFps() < 30)
            w.add("Average FPS is below 30. Try the LOW or POTATO profile.");
        long up = Math.max(1, jvmUptimeSeconds());
        if (PerformanceMonitor.totalGcTimeMs() > 50 * up) // GC ms > 5% of uptime ms
            w.add("The JVM is spending over 5% of its time in garbage collection.");
        double load = processCpuLoad();
        if (load > 0.9) w.add("Game process is using over 90% CPU.");
        return w;
    }
}
