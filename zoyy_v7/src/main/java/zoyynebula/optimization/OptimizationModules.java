package zoyynebula.optimization;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.ParticlesMode;
import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.license.PremiumAccess;
import zoyynebula.license.PremiumFeature;

/**
 * Optimization modules. Phase 1 ships ONLY the modules that are truly implemented:
 *   - Background Performance Mode (caps FPS while the game window is unfocused)
 *   - Frame Time Monitoring (see PerformanceMonitor)
 * The remaining modules are listed with {@link Status#PLANNED} so the GUI shows them as
 * not-yet-active instead of pretending. Each one gets wired in later, one at a time.
 */
public final class OptimizationModules {
    public enum Status { ACTIVE, PLANNED }

    public enum Module {
        ENTITY_CULLING("Entity Culling", "Skips distant entities fully hidden behind block collision geometry.", Status.ACTIVE),
        BLOCK_ENTITY_CULLING("Block Entity Culling", "Skips block entities hidden behind solid blocks.", Status.ACTIVE),
        PARTICLE_REDUCTION("Particle Reduction", "Forces Minecraft particle quality to Minimal while enabled.", Status.ACTIVE),
        ANIMATION_OPTIMIZATION("Animation Optimization", "Reduces entity render distance while enabled.", Status.ACTIVE),
        CHUNK_RENDERING("Chunk Rendering Optimization", "Temporarily lowers render distance by two chunks to reduce chunk workload.", Status.ACTIVE),
        DYNAMIC_FPS("Dynamic FPS", "Caps FPS while a menu is open and restores gameplay FPS.", Status.ACTIVE),
        BACKGROUND_PERFORMANCE("Background Performance Mode", "Caps FPS while the window is not focused.", Status.ACTIVE);

        public final String label, description;
        public final Status status;

        Module(String label, String description, Status status) {
            this.label = label;
            this.description = description;
            this.status = status;
        }
    }

    // state for Background Performance Mode
    // One shared FPS override avoids Dynamic FPS and Background Performance
    // overwriting each other's saved values when both conditions are true.
    private static boolean fpsOverrideApplied = false;
    private static int savedUserFps = 0;
    private static boolean particleReductionApplied = false;
    private static ParticlesMode savedParticleMode = null;
    private static boolean animationApplied = false;
    private static double savedEntityDistance = 1.0;
    private static boolean chunkApplied = false;
    private static int savedViewDistance = 12;
    private static boolean animationQualityApplied = false;
    private static boolean savedEntityShadows = true;
    private static boolean savedViewBobbing = true;
    private static boolean visualEffectsApplied = false;
    private static net.minecraft.client.option.CloudRenderMode savedCloudMode = net.minecraft.client.option.CloudRenderMode.FANCY;

    private OptimizationModules() {}

    public static void tick(MinecraftClient mc) {
        UIConfig c = UIConfigManager.get();
        boolean dynamicAllowed = c.optimizationEnabled && c.dynamicFpsEnabled
                && PremiumAccess.require(PremiumFeature.DYNAMIC_FPS);
        boolean wantDynamic = dynamicAllowed && mc.currentScreen != null;
        boolean wantBackground = c.optimizationEnabled && c.backgroundPerformanceMode && !mc.isWindowFocused();

        // Combine all active caps and apply only the strictest one. This prevents
        // one mode from restoring an FPS value while the other mode still needs a cap.
        int requestedCap = Integer.MAX_VALUE;
        if (wantDynamic) requestedCap = Math.min(requestedCap, c.dynamicMenuFpsCap);
        if (wantBackground) requestedCap = Math.min(requestedCap, c.backgroundFpsCap);

        if (requestedCap != Integer.MAX_VALUE) {
            if (!fpsOverrideApplied) {
                savedUserFps = mc.options.getMaxFps().getValue();
                fpsOverrideApplied = true;
            }
            if (mc.options.getMaxFps().getValue() > requestedCap) {
                mc.options.getMaxFps().setValue(requestedCap);
            }
        } else if (fpsOverrideApplied) {
            mc.options.getMaxFps().setValue(savedUserFps);
            fpsOverrideApplied = false;
        }

        // Animation Optimization: reduce entity draw distance to 75% while enabled.
        boolean animationAllowed = c.optimizationEnabled && c.animationOptimizationEnabled
                && PremiumAccess.require(PremiumFeature.ANIMATION_OPTIMIZATION);
        if (animationAllowed && !animationApplied) {
            savedEntityDistance = mc.options.getEntityDistanceScaling().getValue();
            mc.options.getEntityDistanceScaling().setValue(Math.min(savedEntityDistance, 0.75));
            animationApplied = true;
        } else if (!animationAllowed && animationApplied) {
            mc.options.getEntityDistanceScaling().setValue(savedEntityDistance);
            animationApplied = false;
        }

        // Chunk Rendering: a conservative two-chunk render-distance reduction, restored on exit.
        boolean chunkAllowed = c.optimizationEnabled && c.chunkRenderingEnabled
                && PremiumAccess.require(PremiumFeature.CHUNK_RENDERING);
        if (chunkAllowed && !chunkApplied) {
            savedViewDistance = mc.options.getViewDistance().getValue();
            mc.options.getViewDistance().setValue(Math.max(2, savedViewDistance - 2));
            chunkApplied = true;
        } else if (!chunkAllowed && chunkApplied) {
            mc.options.getViewDistance().setValue(savedViewDistance);
            chunkApplied = false;
        }

        // Animation Quality preset: turn off entity shadows and view bobbing, preserving user values.
        boolean animationQualityAllowed = c.optimizationEnabled && c.animationQualityEnabled
                && PremiumAccess.require(PremiumFeature.ANIMATION_QUALITY);
        if (animationQualityAllowed && !animationQualityApplied) {
            savedEntityShadows = mc.options.getEntityShadows().getValue();
            savedViewBobbing = mc.options.getBobView().getValue();
            mc.options.getEntityShadows().setValue(false);
            mc.options.getBobView().setValue(false);
            animationQualityApplied = true;
        } else if (!animationQualityAllowed && animationQualityApplied) {
            mc.options.getEntityShadows().setValue(savedEntityShadows);
            mc.options.getBobView().setValue(savedViewBobbing);
            animationQualityApplied = false;
        }

        // Visual Effects preset: disable vanilla clouds and restore the original cloud mode later.
        boolean visualEffectsAllowed = c.optimizationEnabled && c.visualEffectsEnabled
                && PremiumAccess.require(PremiumFeature.VISUAL_EFFECTS);
        if (visualEffectsAllowed && !visualEffectsApplied) {
            savedCloudMode = mc.options.getCloudRenderMode().getValue();
            mc.options.getCloudRenderMode().setValue(net.minecraft.client.option.CloudRenderMode.OFF);
            visualEffectsApplied = true;
        } else if (!visualEffectsAllowed && visualEffectsApplied) {
            mc.options.getCloudRenderMode().setValue(savedCloudMode);
            visualEffectsApplied = false;
        }

        // Premium Particle Reduction uses Minecraft's real particle-quality option.
        // Save the player's choice once, enforce MINIMAL while enabled, then restore it.
        boolean particleAllowed = c.optimizationEnabled && c.particleReductionEnabled
                && PremiumAccess.require(PremiumFeature.PARTICLE_REDUCTION);
        if (particleAllowed && !particleReductionApplied) {
            savedParticleMode = mc.options.getParticles().getValue();
            mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
            particleReductionApplied = true;
        } else if (particleAllowed && mc.options.getParticles().getValue() != ParticlesMode.MINIMAL) {
            mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
        } else if (!particleAllowed && particleReductionApplied) {
            if (savedParticleMode != null) mc.options.getParticles().setValue(savedParticleMode);
            savedParticleMode = null;
            particleReductionApplied = false;
        }

    }

    /** Make sure we never leave the user stuck on the background cap. */
    public static void shutdown(MinecraftClient mc) {
        if (animationQualityApplied) {
            mc.options.getEntityShadows().setValue(savedEntityShadows);
            mc.options.getBobView().setValue(savedViewBobbing);
            animationQualityApplied = false;
        }
        if (visualEffectsApplied) {
            mc.options.getCloudRenderMode().setValue(savedCloudMode);
            visualEffectsApplied = false;
        }
        if (animationApplied) {
            mc.options.getEntityDistanceScaling().setValue(savedEntityDistance);
            animationApplied = false;
        }
        if (chunkApplied) {
            mc.options.getViewDistance().setValue(savedViewDistance);
            chunkApplied = false;
        }
        if (particleReductionApplied) {
            if (savedParticleMode != null) mc.options.getParticles().setValue(savedParticleMode);
            savedParticleMode = null;
            particleReductionApplied = false;
        }
        if (fpsOverrideApplied) {
            mc.options.getMaxFps().setValue(savedUserFps);
            fpsOverrideApplied = false;
        }
    }
}
