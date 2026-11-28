package zoyynebula.optimization;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import zoyynebula.ZoyyNebulaClient;
import zoyynebula.config.UIConfig.ProfileSnapshot;

/**
 * The only place that touches vanilla GameOptions. Every control on the Graphics / Performance
 * pages that maps to a real Minecraft option goes through here, so API differences between
 * Minecraft versions are fixed in one file.
 */
public final class VanillaSettings {
    public static final int FPS_UNLIMITED = 260;

    private VanillaSettings() {}

    private static GameOptions o() {
        return MinecraftClient.getInstance().options;
    }

    public static void save() {
        try {
            o().write();
        } catch (Throwable t) {
            ZoyyNebulaClient.LOGGER.warn("Could not write options.txt", t);
        }
    }

    // ---- numeric options
    public static int viewDistance() { return o().getViewDistance().getValue(); }
    public static void setViewDistance(int v) { o().getViewDistance().setValue(clamp(v, 2, 32)); save(); }

    public static int simulationDistance() { return o().getSimulationDistance().getValue(); }
    public static void setSimulationDistance(int v) { o().getSimulationDistance().setValue(clamp(v, 5, 32)); save(); }

    public static int maxFps() { return o().getMaxFps().getValue(); }
    public static void setMaxFps(int v) { o().getMaxFps().setValue(clamp(v, 10, FPS_UNLIMITED)); save(); }

    public static double entityDistance() { return o().getEntityDistanceScaling().getValue(); }
    public static void setEntityDistance(double v) { o().getEntityDistanceScaling().setValue(Math.max(0.5, Math.min(5.0, v))); save(); }

    // ---- booleans
    public static boolean vsync() { return o().getEnableVsync().getValue(); }
    public static void setVsync(boolean v) { o().getEnableVsync().setValue(v); save(); }

    public static boolean smoothLighting() { return o().getAo().getValue(); }
    public static void setSmoothLighting(boolean v) { o().getAo().setValue(v); save(); }

    // ---- enum options exposed as index into a fixed label list
    public static final String[] CLOUDS = {"Off", "Fast", "Fancy"};
    public static final String[] PARTICLES = {"All", "Decreased", "Minimal"};
    public static final String[] GRAPHICS = {"Fast", "Fancy", "Fabulous"};

    public static int cloudsIndex() { return indexOf(CLOUDS, o().getCloudRenderMode().getValue().name()); }
    public static void setCloudsIndex(int i) { o().getCloudRenderMode().setValue(CloudRenderMode.valueOf(CLOUDS[i].toUpperCase())); save(); }

    public static int particlesIndex() { return indexOf(PARTICLES, o().getParticles().getValue().name()); }
    public static void setParticlesIndex(int i) { o().getParticles().setValue(ParticlesMode.valueOf(PARTICLES[i].toUpperCase())); save(); }

    public static int graphicsIndex() { return indexOf(GRAPHICS, o().getGraphicsMode().getValue().name()); }
    public static void setGraphicsIndex(int i) { o().getGraphicsMode().setValue(GraphicsMode.valueOf(GRAPHICS[i].toUpperCase())); save(); }

    // ---- extra weight options (profiles)
    public static int biomeBlend() { return o().getBiomeBlendRadius().getValue(); }
    public static int mipmapLevels() { return o().getMipmapLevels().getValue(); }
    public static boolean entityShadows() { return o().getEntityShadows().getValue(); }
    public static boolean viewBobbing() { return o().getBobView().getValue(); }

    // ---- snapshots (used by profiles)
    public static ProfileSnapshot capture() {
        return new ProfileSnapshot(viewDistance(), simulationDistance(), maxFps(),
                PARTICLES[particlesIndex()].toUpperCase(), CLOUDS[cloudsIndex()].toUpperCase(),
                smoothLighting(), entityDistance(), GRAPHICS[graphicsIndex()].toUpperCase())
                .light(biomeBlend(), mipmapLevels(), entityShadows(), viewBobbing());
    }

    public static void apply(ProfileSnapshot s) {
        o().getViewDistance().setValue(clamp(s.viewDistance, 2, 32));
        o().getSimulationDistance().setValue(clamp(s.simulationDistance, 5, 32));
        o().getMaxFps().setValue(clamp(s.maxFps, 10, FPS_UNLIMITED));
        o().getParticles().setValue(ParticlesMode.valueOf(s.particles));
        o().getCloudRenderMode().setValue(CloudRenderMode.valueOf(s.clouds));
        o().getAo().setValue(s.smoothLighting);
        o().getEntityDistanceScaling().setValue(Math.max(0.5, Math.min(5.0, s.entityDistance)));
        o().getGraphicsMode().setValue(GraphicsMode.valueOf(s.graphics));
        o().getBiomeBlendRadius().setValue(clamp(s.biomeBlend, 0, 7));
        o().getMipmapLevels().setValue(clamp(s.mipmapLevels, 0, 4));
        o().getEntityShadows().setValue(s.entityShadows);
        o().getBobView().setValue(s.viewBobbing);
        save();
    }

    private static int indexOf(String[] labels, String enumName) {
        for (int i = 0; i < labels.length; i++) if (labels[i].equalsIgnoreCase(enumName)) return i;
        return 0;
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
