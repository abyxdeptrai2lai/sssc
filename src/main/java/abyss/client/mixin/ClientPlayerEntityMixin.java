package abyss.client.mixin;

import abyss.client.module.pack.NoSlow;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void abyss$onPlayerTick(CallbackInfo ci) {
    }

    @Inject(method = "shouldSlowDown()Z", at = @At("RETURN"), cancellable = true, require = 0)
    private void abyss$noSlowUse(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && NoSlow.shouldCancelItemSlowdown((ClientPlayerEntity)(Object)this)) {
            cir.setReturnValue(false);
        }
    }
}
