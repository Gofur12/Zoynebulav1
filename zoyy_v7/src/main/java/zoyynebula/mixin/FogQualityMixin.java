package zoyynebula.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.block.enums.CameraSubmersionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.license.PremiumAccess;
import zoyynebula.license.PremiumFeature;
import zoyynebula.optimization.FogQualityMath;

/**
 * Adjusts only the clear-air render-fog interval. Environmental fog modifiers and
 * all camera-submersion cases (water/lava/powder snow) keep their vanilla distances.
 * Blindness/darkness are also left untouched because their FogData interval is
 * applied through the environmental range, not this render-distance pair.
 * The target descriptor is pinned to Yarn 1.21.11+build.1.
 */
@Mixin(FogRenderer.class)
public abstract class FogQualityMixin {
    @ModifyArgs(
            method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V")
    )
    private void zoyyNebula$extendClearAirFog(Args args) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.gameRenderer == null) return;
        Camera camera = client.gameRenderer.getCamera();
        if (camera == null || camera.getSubmersionType() != CameraSubmersionType.NONE) return;

        UIConfig config = UIConfigManager.get();
        if (!config.optimizationEnabled || !config.fogQualityEnabled
                || !PremiumAccess.require(PremiumFeature.FOG_QUALITY)) return;

        // Args: buffer, offset, color, environmentalStart, environmentalEnd,
        // renderDistanceStart, renderDistanceEnd, skyEnd, cloudEnd.
        float start = ((Float) args.get(5)).floatValue();
        float end = ((Float) args.get(6)).floatValue();
        float adjustedEnd = FogQualityMath.adjustedEnd(start, end, config.fogDistanceMultiplier);
        if (adjustedEnd != end) args.set(6, adjustedEnd);
    }
}
