package zoyynebula.gui;

import zoyynebula.optimization.PerformanceMonitor;

import java.lang.management.GarbageCollectorMXBean;

/** MEMORY: real JVM heap numbers, GC counters, live graph. Read-only on purpose (no "memory cleaner"). */
public final class MemoryScreen extends NebulaPage {
    private final float[] history = new float[PerformanceMonitor.MEM_SAMPLES];
    private int historyCount = 0;
    private long nextRefresh = 0;
    private String used = "-", alloc = "-", max = "-", pct = "-", warning = null;
    private String[] gc = new String[0];
    private float fraction = 0;

    public MemoryScreen(PageHost host) {
        super(host);
    }

    @Override
    public PageId id() {
        return PageId.MEMORY;
    }

    @Override
    public void tick() {
        long now = System.currentTimeMillis();
        if (now < nextRefresh) return;
        nextRefresh = now + 500;
        used = String.format("%.0f MB", PerformanceMonitor.usedMb());
        alloc = String.format("%.0f MB", PerformanceMonitor.allocatedMb());
        max = String.format("%.0f MB", PerformanceMonitor.maxMb());
        fraction = PerformanceMonitor.usageFraction();
        pct = String.format("%.1f%%", fraction * 100);
        warning = PerformanceMonitor.memoryWarning();
        historyCount = PerformanceMonitor.memoryHistory(history);
        var beans = PerformanceMonitor.gcBeans();
        if (gc.length != beans.size()) gc = new String[beans.size()];
        int i = 0;
        for (GarbageCollectorMXBean b : beans) {
            long n = b.getCollectionCount(), ms = b.getCollectionTime();
            gc[i++] = b.getName() + ": " + (n < 0 ? "n/a" : n + " collections") + ", " + (ms < 0 ? "n/a" : ms + " ms total");
        }
    }

    @Override
    protected void build() {
        tick();
        addSectionLabel("HEAP");
        addBlock(PerformanceDashboard.CARD_H, (ctx, tr, x, y, w, h, mx, my) -> {
            int cw = (w - 12) / 4;
            int col = fraction >= 0.9f ? Theme.ERROR : fraction >= 0.8f ? Theme.WARN : Theme.TEXT;
            PerformanceDashboard.statCard(ctx, tr, x, y, cw, "USED RAM", used, Theme.TEXT);
            PerformanceDashboard.statCard(ctx, tr, x + cw + 4, y, cw, "ALLOCATED RAM", alloc, Theme.TEXT);
            PerformanceDashboard.statCard(ctx, tr, x + (cw + 4) * 2, y, cw, "MAX HEAP", max, Theme.TEXT);
            PerformanceDashboard.statCard(ctx, tr, x + (cw + 4) * 3, y, cw, "USAGE", pct, col);
        });
        addBlock(10, (ctx, tr, x, y, w, h, mx, my) -> {
            int col = fraction >= 0.9f ? Theme.ERROR : fraction >= 0.8f ? Theme.WARN : Theme.current().accent;
            PerformanceDashboard.bar(ctx, x, y + 3, w, fraction, col);
        });

        addSectionLabel("LIVE USAGE (last 2 minutes)");
        addBlock(78, (ctx, tr, x, y, w, h, mx, my) -> {
            if (!PerformanceMonitor.active()) {
                Draw.panel(ctx, x, y, w, h, Theme.alpha(Theme.current().panel, 0.9f));
                Draw.textCentered(ctx, tr, "Frame Time Monitoring is off (Performance page).", x + w / 2, y + h / 2 - 4, Theme.TEXT_DIM);
                return;
            }
            PerformanceDashboard.graph(ctx, tr, x, y, w, h, history, historyCount, PerformanceMonitor.maxMb(),
                    PerformanceMonitor.maxMb() * 0.8f, "Used heap (MB), top = " + max);
        });

        addSectionLabel("GARBAGE COLLECTION");
        addBlock(Math.max(1, gc.length) * 11 + 12, (ctx, tr, x, y, w, h, mx, my) -> {
            Draw.panel(ctx, x, y, w, h, Theme.alpha(Theme.current().panel, 0.9f));
            if (gc.length == 0) Draw.text(ctx, tr, "No GC information exposed by this JVM.", x + 6, y + 6, Theme.TEXT_DIM);
            for (int i = 0; i < gc.length; i++) Draw.text(ctx, tr, Draw.fit(tr, gc[i], w - 12), x + 6, y + 6 + i * 11, Theme.TEXT);
        });

        addSectionLabel("MEMORY WARNING");
        addBlock(24, (ctx, tr, x, y, w, h, mx, my) -> {
            boolean bad = warning != null;
            Draw.panel(ctx, x, y, w, h, Theme.alpha(bad ? Theme.WARN : Theme.SUCCESS, 0.12f));
            Draw.border(ctx, x, y, w, h, Theme.alpha(bad ? Theme.WARN : Theme.SUCCESS, 0.5f));
            Draw.text(ctx, tr, Draw.fit(tr, bad ? warning : "Memory usage is healthy.", w - 12), x + 6, y + 8,
                    bad ? Theme.WARN : Theme.SUCCESS);
        });
        addBlock(14, (ctx, tr, x, y, w, h, mx, my) ->
                Draw.text(ctx, tr, "No 'clean memory' button on purpose: forcing GC does not help Minecraft.", x + 2, y + 3,
                        Theme.alpha(Theme.TEXT_DIM, 0.8f)));
    }
}
