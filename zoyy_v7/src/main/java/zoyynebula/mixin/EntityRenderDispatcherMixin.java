package zoyynebula.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.license.PremiumAccess;
import zoyynebula.license.PremiumFeature;

/**
 * Conservative entity occlusion test. Only entities farther than eight blocks are tested.
 * Five rays (center and four upper/lower corners) must all hit block collision geometry
 * before the entity is skipped, reducing false culls around edges.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void zoyyNebula$skipOccludedEntity(Entity entity, Frustum frustum,
                                               double x, double y, double z,
                                               CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || entity == null) return;
        UIConfig config = UIConfigManager.get();
        if (!config.optimizationEnabled || !config.entityCullingEnabled
                || !PremiumAccess.require(PremiumFeature.ENTITY_CULLING)) return;
        if (entity == client.player || entity.isGlowing() || entity.hasPassengers()) return;
        if (entity.squaredDistanceTo(client.player) < 64.0) return;

        Vec3d camera = client.gameRenderer.getCamera().getPos();
        Box box = entity.getBoundingBox();
        double insetX = Math.min(0.08, (box.maxX - box.minX) * 0.2);
        double insetY = Math.min(0.08, (box.maxY - box.minY) * 0.2);
        double insetZ = Math.min(0.08, (box.maxZ - box.minZ) * 0.2);
        Vec3d[] samples = new Vec3d[] {
                new Vec3d((box.minX + box.maxX) * 0.5, (box.minY + box.maxY) * 0.5, (box.minZ + box.maxZ) * 0.5),
                new Vec3d(box.minX + insetX, box.minY + insetY, box.minZ + insetZ),
                new Vec3d(box.maxX - insetX, box.minY + insetY, box.minZ + insetZ),
                new Vec3d(box.minX + insetX, box.maxY - insetY, box.maxZ - insetZ),
                new Vec3d(box.maxX - insetX, box.maxY - insetY, box.maxZ - insetZ)
        };

        for (Vec3d target : samples) {
            RaycastContext context = new RaycastContext(camera, target,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, entity);
            if (client.world.raycast(context).getType() == HitResult.Type.MISS) return;
        }
        cir.setReturnValue(false);
    }
}
