package zoyynebula.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.license.PremiumAccess;
import zoyynebula.license.PremiumFeature;

/**
 * Conservative block-entity occlusion culling. A block entity is skipped only when a
 * collider ray from the camera hits a different block before reaching its own block.
 * Close targets are left alone to avoid needless raycasts and edge artefacts.
 */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void zoyyNebula$skipOccludedBlockEntity(BlockEntity blockEntity, float tickDelta,
                                                    net.minecraft.client.util.math.MatrixStack matrices,
                                                    net.minecraft.client.render.VertexConsumerProvider vertexConsumers,
                                                    CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || blockEntity == null) return;

        UIConfig config = UIConfigManager.get();
        if (!config.optimizationEnabled || !config.blockEntityCullingEnabled
                || !PremiumAccess.require(PremiumFeature.BLOCK_ENTITY_CULLING)) return;

        BlockPos targetPos = blockEntity.getPos();
        if (client.player.squaredDistanceTo(Vec3d.ofCenter(targetPos)) < 36.0) return;

        Vec3d camera = client.gameRenderer.getCamera().getPos();
        Vec3d target = Vec3d.ofCenter(targetPos);
        RaycastContext context = new RaycastContext(camera, target,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, client.player);
        HitResult hit = client.world.raycast(context);

        // A hit on the target block means it is visible. A MISS is also treated as visible
        // (for example, signs and other blocks with no collision shape).
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos hitPos = ((BlockHitResult) hit).getBlockPos();
            if (!hitPos.equals(targetPos)) ci.cancel();
        }
    }
}
