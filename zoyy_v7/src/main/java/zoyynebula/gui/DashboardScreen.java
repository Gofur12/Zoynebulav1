package zoyynebula.gui;

import net.minecraft.client.MinecraftClient;
import zoyynebula.ZoyyNebulaClient;
import zoyynebula.audio.UISound;
import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.gui.widget.NebulaButton;
import zoyynebula.gui.widget.NebulaDropdown;
import zoyynebula.optimization.PerformanceMonitor;
import zoyynebula.optimization.ProfileManager;
import zoyynebula.optimization.ProfileManager.Profile;
import zoyynebula.optimization.SystemInfo;

/** HOME: welcome, live stat cards (real data), active profile, quick actions. */
public final class DashboardScreen extends NebulaPage {
    private long nextRefresh = 0;
    private String fps = "-", avg = "-", min = "-", ft = "-", used = "-", alloc = "-", max = "-", cpu = "-", status = "-";

    public DashboardScreen(PageHost host) {
        super(host);
    }

    @Override
    public PageId id() {
        return PageId.HOME;
    }

    @Override
    public void tick() {
        long now = System.currentTimeMillis();
        if (now < nextRefresh) return; // strings are rebuilt twice per second, not every frame
        nextRefresh = now + 500;
        if (PerformanceMonitor.active()) {
            fps = String.valueOf(PerformanceMonitor.fps());
            avg = String.format("%.0f", PerformanceMonitor.averageFps());
            min = String.format("%.0f", PerformanceMonitor.minFps());
            ft = String.format("%.1f ms", PerformanceMonitor.frameTimeMs());
        } else {
            fps = avg = min = ft = "monitoring off";
        }
        used = String.format("%.0f MB", PerformanceMonitor.usedMb());
        alloc = String.format("%.0f MB", PerformanceMonitor.allocatedMb());
        max = String.format("%.0f MB", PerformanceMonitor.maxMb());
        double load = SystemInfo.processCpuLoad();
        cpu = SystemInfo.logicalProcessors() + " threads" + (load >= 0 ? String.format(" | %.0f%%", load * 100) : "");
        MinecraftClient mc = MinecraftClient.getInstance();
        status = mc.world == null ? "Main menu" : (mc.isInSingleplayer() ? "In singleplayer world" : "In multiplayer world");
    }

    @Override
    protected void build() {
        tick();
        UIConfig c = UIConfigManager.get();

        addBlock(44, (ctx, tr, x, y, w, h, mx, my) -> {
            Theme t = Theme.current();
            Draw.panel(ctx, x, y, w, h, Theme.alpha(t.panel, 0.92f));
            Draw.border(ctx, x, y, w, h, Theme.alpha(t.accent, 0.35f));
            Draw.glow(ctx, x, y, w, h, t.accent, 0.4f);
            if (!TextureAssets.draw(ctx, TextureAssets.LOGO, x + 6, y + 6, 32, 32, 128, 128, 0xFFFFFFFF)) {
                Draw.panel(ctx, x + 8, y + 8, 28, 28, Theme.alpha(t.accent, 0.8f));
                Draw.textCentered(ctx, tr, "Z", x + 22, y + 18, Theme.TEXT);
            }
            Draw.textShadow(ctx, tr, "Welcome to ZOYY NEBULA", x + 46, y + 7, Theme.TEXT);
            Draw.text(ctx, tr, Draw.fit(tr, "Minecraft " + ZoyyNebulaClient.minecraftVersion()
                    + "  |  Mod " + ZoyyNebulaClient.modVersion(), w - 54), x + 46, y + 19, Theme.TEXT_DIM);
            Draw.text(ctx, tr, Draw.fit(tr, "Status: " + status, w - 54), x + 46, y + 30, t.accent2);
        });

        addSectionLabel("LIVE PERFORMANCE");
        addBlock(PerformanceDashboard.CARD_H * 2 + 4, (ctx, tr, x, y, w, h, mx, my) -> {
            int cw = (w - 12) / 4;
            int r2 = y + PerformanceDashboard.CARD_H + 4;
            PerformanceDashboard.statCard(ctx, tr, x, y, cw, "FPS", fps, Theme.TEXT);
            PerformanceDashboard.statCard(ctx, tr, x + cw + 4, y, cw, "AVERAGE FPS", avg, Theme.TEXT);
            PerformanceDashboard.statCard(ctx, tr, x + (cw + 4) * 2, y, cw, "MINIMUM FPS", min, Theme.TEXT);
            PerformanceDashboard.statCard(ctx, tr, x + (cw + 4) * 3, y, cw, "FRAME TIME", ft, Theme.TEXT);
            PerformanceDashboard.statCard(ctx, tr, x, r2, cw, "RAM USED", used, Theme.TEXT);
            PerformanceDashboard.statCard(ctx, tr, x + cw + 4, r2, cw, "RAM ALLOCATED", alloc, Theme.TEXT);
            PerformanceDashboard.statCard(ctx, tr, x + (cw + 4) * 2, r2, cw, "MAX HEAP", max, Theme.TEXT);
            PerformanceDashboard.statCard(ctx, tr, x + (cw + 4) * 3, r2, cw, "CPU", cpu, Theme.TEXT);
        });

        addSectionLabel("ACTIVE OPTIMIZATION PROFILE");
        addBlock(30, (ctx, tr, x, y, w, h, mx, my) -> {
            Theme t = Theme.current();
            Profile p = ProfileManager.active();
            Draw.panel(ctx, x, y, w, h, Theme.alpha(t.panel, 0.92f));
            Draw.text(ctx, tr, "Profile: " + (p == null ? "None" : p.name()), x + 8, y + 6, Theme.TEXT);
            Draw.text(ctx, tr, "Status: " + ProfileManager.statusText()
                    + (UIConfigManager.get().optimizationEnabled ? "" : "  (optimization OFF)"), x + 8, y + 17,
                    UIConfigManager.get().profileModified ? Theme.WARN : Theme.TEXT_DIM);
        });
        String[] names = new String[Profile.values().length + 1];
        names[0] = "Select...";
        for (Profile p : Profile.values()) names[p.ordinal() + 1] = p.name();
        addRow(new NebulaDropdown("Quick profile", "Applies a profile immediately (real Minecraft video settings).", names,
                () -> {
                    Profile p = ProfileManager.active();
                    return p == null ? 0 : p.ordinal() + 1;
                },
                i -> {
                    if (i <= 0) return;
                    Profile p = Profile.values()[i - 1];
                    if (ProfileManager.apply(p)) host.toast(p.name() + " profile applied", PageHost.ToastKind.PROFILE);
                    else host.toast("No saved CUSTOM profile yet", PageHost.ToastKind.ERROR);
                }), NebulaDropdown.HEIGHT);

        addSectionLabel("QUICK ACTIONS");
        addRowOf(20,
                new NebulaButton("Enable Optimization", "Turns the optimization modules ON.", () -> {
                    c.optimizationEnabled = true;
                    UIConfigManager.markChanged();
                    host.toast("Optimization enabled", PageHost.ToastKind.SUCCESS);
                }).sound(UISound.TOGGLE_ON),
                new NebulaButton("Disable Optimization", "Turns the optimization modules OFF. Your Minecraft video settings stay as they are.", () -> {
                    c.optimizationEnabled = false;
                    UIConfigManager.markChanged();
                    host.toast("Optimization disabled", PageHost.ToastKind.INFO);
                }).sound(UISound.TOGGLE_OFF));
        addRowOf(20,
                new NebulaButton("Open Performance Settings", "Jump to the Performance page.", () -> host.navigate(PageId.PERFORMANCE)).primary(),
                new NebulaButton("Restore Default Settings",
                        "Resets ZOYY NEBULA settings (sound, appearance, modules) to defaults. Your saved CUSTOM profile and Minecraft video settings are not touched.",
                        () -> {
                            UIConfigManager.resetAll();
                            host.toast("ZOYY NEBULA settings restored to defaults", PageHost.ToastKind.SUCCESS);
                        }).confirm());
    }
}
