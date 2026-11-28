package zoyynebula.gui;

import net.fabricmc.loader.api.FabricLoader;
import zoyynebula.ZoyyNebulaClient;
import zoyynebula.gui.widget.NebulaButton;
import zoyynebula.license.LicenseManager;

/** ABOUT: version info, shortcuts and an honest feature-status list. */
public final class AboutScreen extends NebulaPage {
    private static final String[] SHORTCUTS = {
            "F12  open / close this menu (while no other screen is open)",
            "SHIFT + F12  open in Safe Mode for this session",
            "ESC  go back to the previous page; closes the menu on the first page",
            "Settings save automatically after every change",
    };

    private static final String[][] STATUS = {
            {"OK", "Menu, navigation, themes, animations, Safe Mode"},
            {"OK", "UI sound engine + 11 original sounds, volume and switches"},
            {"OK", "Profiles, render/simulation distance, FPS cap, VSync, clouds, particles, lighting"},
            {"OK", "Live FPS / memory / GC / CPU info, Background Performance Mode"},
            {"OK", "SUPER PERFORMANCE profile (phones) + optional Lite Terrain pack"},
            {"LOCKED", "Custom Cosmic Sky (renderer pending)"},
            {"PREMIUM", "Entity Culling, Block Entity Culling, Particle Reduction"},
            {"PREMIUM", "Animation Optimization, Chunk Rendering, Dynamic FPS"},
            {"MIXED", "Ambient Sound and Fog pending; Animation Quality and Visual Effects wired"},
    };

    public AboutScreen(PageHost host) {
        super(host);
    }

    @Override
    public PageId id() {
        return PageId.ABOUT;
    }

    @Override
    protected void build() {
        addBlock(44, (ctx, tr, x, y, w, h, mx, my) -> {
            Theme t = Theme.current();
            Draw.panel(ctx, x, y, w, h, Theme.alpha(t.panel, 0.92f));
            Draw.border(ctx, x, y, w, h, Theme.alpha(t.accent, 0.35f));
            Draw.textShadow(ctx, tr, "ZOYY NEBULA", x + 10, y + 7, Theme.TEXT);
            Draw.text(ctx, tr, "Version " + ZoyyNebulaClient.modVersion() + "  |  Minecraft " + ZoyyNebulaClient.minecraftVersion()
                    + "  |  Fabric Loader " + loaderVersion(), x + 10, y + 19, Theme.TEXT_DIM);
            Draw.text(ctx, tr, Draw.fit(tr, "Config: config/zoyynebula.json", w - 20), x + 10, y + 30, t.accent2);
        });

        addSectionLabel("SHORTCUTS");
        addBlock(SHORTCUTS.length * 11 + 10, (ctx, tr, x, y, w, h, mx, my) -> {
            Draw.panel(ctx, x, y, w, h, Theme.alpha(Theme.current().panel, 0.92f));
            for (int i = 0; i < SHORTCUTS.length; i++)
                Draw.text(ctx, tr, Draw.fit(tr, SHORTCUTS[i], w - 12), x + 6, y + 6 + i * 11, Theme.TEXT);
        });

        addSectionLabel("FEATURE STATUS");
        addBlock(STATUS.length * 11 + 10, (ctx, tr, x, y, w, h, mx, my) -> {
            Draw.panel(ctx, x, y, w, h, Theme.alpha(Theme.current().panel, 0.92f));
            boolean premium = LicenseManager.isPremium();
            for (int i = 0; i < STATUS.length; i++) {
                String state = STATUS[i][0];
                if (state.equals("PREMIUM")) state = premium ? "ACCESS" : "LOCKED";
                boolean ok = state.equals("OK") || state.equals("ACCESS");
                String marker = "[" + state + "]";
                Draw.text(ctx, tr, marker, x + 6, y + 6 + i * 11, ok ? Theme.SUCCESS : Theme.WARN);
                Draw.text(ctx, tr, Draw.fit(tr, STATUS[i][1], w - 62), x + 54, y + 6 + i * 11, Theme.TEXT);
            }
        });
        addBlock(22, (ctx, tr, x, y, w, h, mx, my) -> {
            boolean premium = LicenseManager.isPremium();
            String line = premium
                    ? "Premium access active. Some listed modules are still under development."
                    : "Activate a Premium key in the PREMIUM page. Locked modules are not implemented yet.";
            Draw.text(ctx, tr, Draw.fit(tr, line, w - 4), x + 2, y + 5,
                    premium ? Theme.SUCCESS : Theme.TEXT_DIM);
        });
        addBlock(24, (ctx, tr, x, y, w, h, mx, my) -> {
            Draw.text(ctx, tr, Draw.fit(tr, "All sounds are synthesized from scratch by tools/generate_sounds.py.", w - 4), x + 2, y + 2, Theme.TEXT_DIM);
            Draw.text(ctx, tr, Draw.fit(tr, "No third-party audio or art is used.", w - 4), x + 2, y + 13, Theme.TEXT_DIM);
        });
        addRow(new NebulaButton("Back to Home", "Return to the dashboard.", () -> host.navigate(PageId.HOME)), 20);
    }

    private static String loaderVersion() {
        return FabricLoader.getInstance().getModContainer("fabricloader")
                .map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("?");
    }
}
