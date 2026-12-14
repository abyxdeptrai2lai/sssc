package abyss.client.mixin;

import abyss.client.module.pack.FPSBoost;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(
        method = "renderShadow(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/entity/Entity;FFLnet/minecraft/world/WorldView;F)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void abyss$disableEntityShadow(MatrixStack matrices,
            VertexConsumerProvider vertices, Entity entity, float opacity, float tickDelta,
            WorldView world, float radius, CallbackInfo ci) {
        if (FPSBoost.disableEntityShadows()) ci.cancel();
    }
}
