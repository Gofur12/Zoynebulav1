package zoyynebula.gui;

import zoyynebula.ZoyyNebulaClient;
import zoyynebula.optimization.SystemInfo;

import java.util.ArrayList;
import java.util.List;

/** CPU & SYSTEM: only data the JVM can really provide; unavailable values say so. */
public final class CpuSystemScreen extends NebulaPage {
    private long nextRefresh = 0;
    private final List<String[]> rows = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();

    public CpuSystemScreen(PageHost host) {
        super(host);
    }

    @Override
    public PageId id() {
        return PageId.CPU_SYSTEM;
    }

    @Override
    public void tick() {
        long now = System.currentTimeMillis();
        if (now < nextRefresh) return;
        nextRefresh = now + 1000;
        rows.clear();
        String cpu = SystemInfo.cpuName();
        rows.add(new String[]{"Processor", cpu != null ? cpu : "Name not exposed by this OS"});
        rows.add(new String[]{"Logical processors", String.valueOf(SystemInfo.logicalProcessors())});
        double load = SystemInfo.processCpuLoad();
        rows.add(new String[]{"Game CPU load", load >= 0 ? String.format("%.0f%%", load * 100) : "Not reported"});
        double avg = SystemInfo.loadAverage();
        rows.add(new String[]{"System load average", avg >= 0 ? String.format("%.2f", avg) : "Not available on this OS"});
        rows.add(new String[]{"Operating system", SystemInfo.osDescription()});
        rows.add(new String[]{"Java runtime", SystemInfo.javaDescription()});
        rows.add(new String[]{"Minecraft", ZoyyNebulaClient.minecraftVersion()});
        rows.add(new String[]{"JVM uptime", SystemInfo.jvmUptimeSeconds() / 60 + " min"});
        rows.add(new String[]{"Background workload", SystemInfo.workloadSummary()});
        warnings.clear();
        warnings.addAll(SystemInfo.warnings());
    }

    @Override
    protected void build() {
        tick();
        addSectionLabel("SYSTEM");
        addBlock(rows.size() * 11 + 10, (ctx, tr, x, y, w, h, mx, my) -> {
            Theme t = Theme.current();
            Draw.panel(ctx, x, y, w, h, Theme.alpha(t.panel, 0.92f));
            for (int i = 0; i < rows.size(); i++) {
                String[] r = rows.get(i);
                int ry = y + 6 + i * 11;
                Draw.text(ctx, tr, r[0], x + 6, ry, Theme.TEXT_DIM);
                int vx = x + 110;
                Draw.text(ctx, tr, Draw.fit(tr, r[1], w - 116), vx, ry, Theme.TEXT);
            }
        });
        addSectionLabel("PERFORMANCE WARNINGS");
        addBlock(Math.max(1, warnings.size()) * 11 + 10, (ctx, tr, x, y, w, h, mx, my) -> {
            boolean any = !warnings.isEmpty();
            int col = any ? Theme.WARN : Theme.SUCCESS;
            Draw.panel(ctx, x, y, w, h, Theme.alpha(col, 0.1f));
            Draw.border(ctx, x, y, w, h, Theme.alpha(col, 0.45f));
            if (!any) Draw.text(ctx, tr, "No warnings.", x + 6, y + 6, Theme.SUCCESS);
            for (int i = 0; i < warnings.size(); i++)
                Draw.text(ctx, tr, Draw.fit(tr, "! " + warnings.get(i), w - 12), x + 6, y + 6 + i * 11, Theme.WARN);
        });
    }
}
