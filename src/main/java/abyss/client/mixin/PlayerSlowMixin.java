package abyss.client.mixin;

import abyss.client.module.pack.NoSlow;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerSlowMixin {
    @Inject(method = "slowMovement(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$noBlockSlow(BlockState state, Vec3d multiplier, CallbackInfo ci) {
        if ((Object)this instanceof ClientPlayerEntity && NoSlow.shouldCancelBlockSlowdown(state)) {
            ci.cancel();
        }
    }
}
