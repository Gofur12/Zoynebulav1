package zoyynebula.gui;

import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.gui.widget.NebulaSlider;
import zoyynebula.gui.widget.NebulaToggle;
import zoyynebula.optimization.OptimizationModules.Module;
import zoyynebula.optimization.OptimizationModules.Status;
import zoyynebula.optimization.PerformanceMonitor;
import zoyynebula.optimization.ProfileManager;
import zoyynebula.optimization.VanillaSettings;
import zoyynebula.license.LicenseManager;
import zoyynebula.license.PremiumAccess;
import zoyynebula.license.PremiumFeature;

/**
 * PERFORMANCE. Planned modules are shown LOCKED with a "PHASE 2" badge (they do nothing yet, and the
 * page says so). Active controls are connected to real config values or real Minecraft options.
 */
public final class PerformanceScreen extends NebulaPage {
    public PerformanceScreen(PageHost host) {
        super(host);
    }

    @Override
    public PageId id() {
        return PageId.PERFORMANCE;
    }

    @Override
    protected void build() {
        UIConfig c = UIConfigManager.get();

        addSectionLabel("OPTIMIZATION MODULES");
        addRow(new NebulaToggle("Optimization Enabled", "Master switch for all modules below.",
                "When OFF, no optimization module runs. Minecraft video settings are not changed.",
                () -> c.optimizationEnabled, v -> c.optimizationEnabled = v), NebulaToggle.HEIGHT);

        for (Module m : Module.values()) {
            if (m == Module.ENTITY_CULLING) {
                if (PremiumAccess.require(PremiumFeature.ENTITY_CULLING)) {
                    addRow(new NebulaToggle("Entity Culling [PREMIUM]", m.description,
                            "Tests distant entities against block collision geometry. The entity is skipped only when all five visibility samples are blocked. Nearby, glowing, and passenger-carrying entities are excluded.",
                            () -> c.entityCullingEnabled, v -> c.entityCullingEnabled = v), NebulaToggle.HEIGHT);
                } else {
                    addRow(new NebulaToggle("Entity Culling [LOCKED]", m.description, "PREMIUM",
                            "Requires an active Premium Key. Activate it in the Premium page."), NebulaToggle.HEIGHT);
                }
            } else if (m == Module.BLOCK_ENTITY_CULLING) {
                if (PremiumAccess.require(PremiumFeature.BLOCK_ENTITY_CULLING)) {
                    addRow(new NebulaToggle("Block Entity Culling [PREMIUM]", m.description,
                            "Skips a block entity only when a camera-to-target ray hits a different solid block first. Targets within 6 blocks and targets without a collision hit are kept visible.",
                            () -> c.blockEntityCullingEnabled, v -> c.blockEntityCullingEnabled = v), NebulaToggle.HEIGHT);
                } else {
                    addRow(new NebulaToggle("Block Entity Culling [LOCKED]", m.description, "PREMIUM",
                            "Requires an active Premium Key. Activate it in the Premium page."), NebulaToggle.HEIGHT);
                }
            } else if (m == Module.PARTICLE_REDUCTION) {
                if (PremiumAccess.require(PremiumFeature.PARTICLE_REDUCTION)) {
                    addRow(new NebulaToggle("Particle Reduction [PREMIUM]", m.description,
                            "Forces Minecraft's particle quality to Minimal. Your previous particle setting is restored when disabled or when Premium expires.",
                            () -> c.particleReductionEnabled, v -> c.particleReductionEnabled = v), NebulaToggle.HEIGHT);
                } else {
                    addRow(new NebulaToggle("Particle Reduction [LOCKED]", m.description, "PREMIUM",
                            "Requires an active Premium Key. Activate it in the Premium page."), NebulaToggle.HEIGHT);
                }
            } else if (m == Module.ANIMATION_OPTIMIZATION) {
                if (PremiumAccess.require(PremiumFeature.ANIMATION_OPTIMIZATION)) {
                    addRow(new NebulaToggle("Animation Optimization [PREMIUM]", m.description,
                            "Sets entity render distance to at most 75% while active, then restores your previous value.",
                            () -> c.animationOptimizationEnabled, v -> c.animationOptimizationEnabled = v), NebulaToggle.HEIGHT);
                } else addRow(new NebulaToggle("Animation Optimization [LOCKED]", m.description, "PREMIUM", "Requires an active Premium Key."), NebulaToggle.HEIGHT);
            } else if (m == Module.CHUNK_RENDERING) {
                if (PremiumAccess.require(PremiumFeature.CHUNK_RENDERING)) {
                    addRow(new NebulaToggle("Chunk Rendering [PREMIUM]", m.description,
                            "Temporarily reduces render distance by two chunks to reduce chunk rendering workload. Restores it when disabled.",
                            () -> c.chunkRenderingEnabled, v -> c.chunkRenderingEnabled = v), NebulaToggle.HEIGHT);
                } else addRow(new NebulaToggle("Chunk Rendering [LOCKED]", m.description, "PREMIUM", "Requires an active Premium Key."), NebulaToggle.HEIGHT);
            } else if (m == Module.DYNAMIC_FPS) {
                if (PremiumAccess.require(PremiumFeature.DYNAMIC_FPS)) {
                    addRow(new NebulaToggle("Dynamic FPS [PREMIUM]", m.description,
                            "Caps FPS to the configured value while any menu screen is open, then restores the previous cap.",
                            () -> c.dynamicFpsEnabled, v -> c.dynamicFpsEnabled = v), NebulaToggle.HEIGHT);
                    addRow(new NebulaSlider("Menu FPS cap", "FPS cap while a menu is open.", 15, 60, 5,
                            () -> c.dynamicMenuFpsCap, v -> c.dynamicMenuFpsCap = v.intValue(), v -> (int) v + " FPS", null),
                            NebulaSlider.HEIGHT);
                } else {
                    addRow(new NebulaToggle("Dynamic FPS [LOCKED]", m.description, "PREMIUM",
                            "Requires an active Premium Key. Activate it in the Premium page."), NebulaToggle.HEIGHT);
                }
            } else if (m.status == Status.PLANNED) {
                addRow(new NebulaToggle(m.label, m.description, "PHASE 2",
                        "Not implemented yet. This switch is locked and the module does nothing today; it will be wired in a later phase."),
                        NebulaToggle.HEIGHT);
            } else {
                addRow(new NebulaToggle(m.label, m.description,
                        "Lowers the FPS cap while the game window is not focused, and restores it when you come back. Not written to options.txt.",
                        () -> c.backgroundPerformanceMode, v -> c.backgroundPerformanceMode = v), NebulaToggle.HEIGHT);
                addRow(new NebulaSlider("Background FPS cap", "FPS limit used while the window is unfocused.", 5, 60, 5,
                        () -> c.backgroundFpsCap, v -> c.backgroundFpsCap = v.intValue(), v -> (int) v + " FPS", null),
                        NebulaSlider.HEIGHT);
            }
        }

        addRow(new NebulaToggle("Frame Time Monitoring", "Samples FPS and memory for the dashboards.",
                "Turn OFF to stop all sampling. The Home and Memory pages then show 'monitoring off'.",
                () -> c.frameTimeMonitoring, v -> c.frameTimeMonitoring = v), NebulaToggle.HEIGHT);

        addSectionLabel("MINECRAFT SETTINGS (applied immediately)");
        addRow(new NebulaSlider("Render Distance", "Chunks rendered around you. Lower = faster.", 2, 32, 1,
                VanillaSettings::viewDistance, v -> VanillaSettings.setViewDistance(v.intValue()),
                v -> (int) v + " chunks", ProfileManager::markModified), NebulaSlider.HEIGHT);
        addRow(new NebulaSlider("Simulation Distance", "Chunks where entities and blocks tick. Lower = less CPU.", 5, 32, 1,
                VanillaSettings::simulationDistance, v -> VanillaSettings.setSimulationDistance(v.intValue()),
                v -> (int) v + " chunks", ProfileManager::markModified), NebulaSlider.HEIGHT);
        addBlock(24, (ctx, tr, x, y, w, h, mx, my) -> {
            Draw.panel(ctx, x, y, w, h, Theme.alpha(Theme.current().panel, 0.7f));
            Draw.text(ctx, tr, Draw.fit(tr, recommendation(), w - 12), x + 6, y + 8, Theme.current().accent2);
        });
        addRow(new NebulaSlider("FPS Limiter", "Maximum frames per second.", 10, VanillaSettings.FPS_UNLIMITED, 10,
                VanillaSettings::maxFps, v -> VanillaSettings.setMaxFps(v.intValue()),
                v -> v >= VanillaSettings.FPS_UNLIMITED ? "Unlimited" : (int) v + " FPS", ProfileManager::markModified),
                NebulaSlider.HEIGHT);
    }

    /** Advice computed from the real average FPS and current render distance. */
    private static String recommendation() {
        if (!PerformanceMonitor.active() || PerformanceMonitor.averageFps() <= 0) {
            return "Recommendation: enable Frame Time Monitoring to get one.";
        }
        float avg = PerformanceMonitor.averageFps();
        int rec = avg < 40 ? 6 : avg < 80 ? 8 : avg < 140 ? 10 : 12;
        rec = Math.min(rec, VanillaSettings.viewDistance());
        return String.format("Recommended simulation distance: %d chunks (avg %.0f FPS, now %d)",
                Math.max(5, rec), avg, VanillaSettings.simulationDistance());
    }
}
