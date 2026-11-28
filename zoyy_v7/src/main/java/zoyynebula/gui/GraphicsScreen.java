package zoyynebula.gui;

import zoyynebula.gui.widget.NebulaDropdown;
import zoyynebula.gui.widget.NebulaSlider;
import zoyynebula.gui.widget.NebulaToggle;
import zoyynebula.optimization.ProfileManager;
import zoyynebula.optimization.ProfileManager.Profile;
import zoyynebula.optimization.VanillaSettings;
import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.license.PremiumAccess;
import zoyynebula.license.PremiumFeature;

/** GRAPHICS: presets + custom controls bound to real Minecraft options. Missing options are locked. */
public final class GraphicsScreen extends NebulaPage {
    public GraphicsScreen(PageHost host) {
        super(host);
    }

    @Override
    public PageId id() {
        return PageId.GRAPHICS;
    }

    @Override
    protected void build() {
        addSectionLabel("PRESET");
        // built from the enum so a new profile can never be missing from (or misaligned in) this list
        Profile[] all = Profile.values();
        String[] presets = new String[all.length];
        presets[0] = "Select...";
        for (int k = 0; k < all.length - 1; k++) presets[k + 1] = all[k].name().replace('_', ' ');
        addRow(new NebulaDropdown("Quality preset", "Applies a ready-made set of video settings. Same values as the Profiles page.", presets,
                () -> {
                    Profile p = ProfileManager.active();
                    return (p == null || p == Profile.CUSTOM || ProfileManager.active() == null
                            || zoyynebula.config.UIConfigManager.get().profileModified) ? 0 : p.ordinal() + 1;
                },
                i -> {
                    if (i <= 0) return;
                    ProfileManager.apply(Profile.values()[i - 1]);
                    host.toast(presets[i] + " preset applied", PageHost.ToastKind.PROFILE);
                }), NebulaDropdown.HEIGHT);

        addSectionLabel("CUSTOM (changes mark the profile as modified)");
        addRow(new NebulaDropdown("Graphics Quality", "Fast / Fancy / Fabulous rendering mode.", VanillaSettings.GRAPHICS,
                VanillaSettings::graphicsIndex, i -> { VanillaSettings.setGraphicsIndex(i); ProfileManager.markModified(); }),
                NebulaDropdown.HEIGHT);
        addRow(new NebulaDropdown("Cloud Quality", "Off removes clouds completely.", VanillaSettings.CLOUDS,
                VanillaSettings::cloudsIndex, i -> { VanillaSettings.setCloudsIndex(i); ProfileManager.markModified(); }),
                NebulaDropdown.HEIGHT);
        addRow(new NebulaDropdown("Particle Quality", "How many particles Minecraft spawns.", VanillaSettings.PARTICLES,
                VanillaSettings::particlesIndex, i -> { VanillaSettings.setParticlesIndex(i); ProfileManager.markModified(); }),
                NebulaDropdown.HEIGHT);
        addRow(new NebulaToggle("Smooth Lighting", "Smooth shading of blocks.", "Turning this off gives a small FPS boost.",
                VanillaSettings::smoothLighting, v -> { VanillaSettings.setSmoothLighting(v); ProfileManager.markModified(); }),
                NebulaToggle.HEIGHT);
        addRow(new NebulaSlider("Render Distance", "Chunks rendered around you.", 2, 32, 1,
                VanillaSettings::viewDistance, v -> VanillaSettings.setViewDistance(v.intValue()),
                v -> (int) v + " chunks", ProfileManager::markModified), NebulaSlider.HEIGHT);
        addRow(new NebulaSlider("Entity Render Distance", "How far away entities are drawn (percent of default).", 0.5, 5.0, 0.1,
                VanillaSettings::entityDistance, VanillaSettings::setEntityDistance,
                v -> Math.round(v * 100) + "%", ProfileManager::markModified), NebulaSlider.HEIGHT);
        addRow(new NebulaToggle("VSync", "Sync frames to your monitor's refresh rate.", "Prevents tearing; can lower FPS.",
                VanillaSettings::vsync, v -> { VanillaSettings.setVsync(v); ProfileManager.markModified(); }),
                NebulaToggle.HEIGHT);
        addRow(new NebulaSlider("Max FPS", "Maximum frames per second.", 10, VanillaSettings.FPS_UNLIMITED, 10,
                VanillaSettings::maxFps, v -> VanillaSettings.setMaxFps(v.intValue()),
                v -> v >= VanillaSettings.FPS_UNLIMITED ? "Unlimited" : (int) v + " FPS", ProfileManager::markModified),
                NebulaSlider.HEIGHT);

        UIConfig premium = UIConfigManager.get();
        addSectionLabel("PREMIUM VISUAL CONTROLS");
        addRow(PremiumAccess.require(PremiumFeature.ANIMATION_QUALITY)
                ? new NebulaToggle("Animation Quality [PREMIUM]", "Disable entity shadows and view bobbing for a lighter animation presentation.",
                    "Applies vanilla visual options and restores the previous values when switched off.",
                    () -> premium.animationQualityEnabled, v -> { premium.animationQualityEnabled = v; UIConfigManager.markChanged(); })
                : new NebulaToggle("Animation Quality [LOCKED]", "Premium animation quality preset.", "PREMIUM", "Requires an active Premium Key."), NebulaToggle.HEIGHT);
        addRow(PremiumAccess.require(PremiumFeature.VISUAL_EFFECTS)
                ? new NebulaToggle("Visual Effects [PREMIUM]", "Disable vanilla clouds to reduce a visual effect workload.",
                    "Sets cloud rendering to OFF and restores the previous cloud mode when disabled.",
                    () -> premium.visualEffectsEnabled, v -> { premium.visualEffectsEnabled = v; UIConfigManager.markChanged(); })
                : new NebulaToggle("Visual Effects [LOCKED]", "Premium visual effects controls.", "PREMIUM", "Requires an active Premium Key."), NebulaToggle.HEIGHT);
        if (PremiumAccess.require(PremiumFeature.FOG_QUALITY)) {
            addRow(new NebulaToggle("Fog Quality [PREMIUM]", "Adjust clear-air fog distance; vanilla environmental fog is preserved.",
                    "Only changes clear-air render fog. Water, lava, powder snow, blindness and darkness retain vanilla fog.",
                    () -> premium.fogQualityEnabled, v -> { premium.fogQualityEnabled = v; UIConfigManager.markChanged(); }), NebulaToggle.HEIGHT);
            addRow(new NebulaSlider("Fog Distance", "Multiplier for normal clear-air fog distance.", 1.0, 2.0, 0.05,
                    () -> premium.fogDistanceMultiplier, v -> premium.fogDistanceMultiplier = v.floatValue(),
                    v -> String.format(java.util.Locale.ROOT, "%.0f%%", v * 100.0), UIConfigManager::markChanged), NebulaSlider.HEIGHT);
        } else {
            addRow(new NebulaToggle("Fog Quality [LOCKED]", "Premium fog distance control.", "PREMIUM", "Requires an active Premium Key."), NebulaToggle.HEIGHT);
            addRow(new NebulaToggle("Fog Distance [LOCKED]", "Adjust clear-air fog distance.", "PREMIUM", "Requires an active Premium Key."), NebulaToggle.HEIGHT);
        }
        addRow(new NebulaToggle("Custom Cosmic Sky [LOCKED]", "Six cosmic sky textures are included as assets.", "PREMIUM", "GPU sky renderer is not implemented yet. This feature remains locked; vanilla sky is unchanged."), NebulaToggle.HEIGHT);
    }
}
