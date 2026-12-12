package abyss.client.mixin;

import abyss.client.modules.impl.FastPlace;
import abyss.client.modules.impl.Timer;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Shadow private int itemUseCooldown;

    @Inject(method = "tick", at = @At("HEAD"))
    private void abyss$onTick(CallbackInfo ci) {
        if (FastPlace.isActive()) {
            this.itemUseCooldown = 0;
        }
    }

    @Inject(method = "getTickDelta", at = @At("RETURN"), cancellable = true, require = 0)
    private void abyss$onGetTickDelta(CallbackInfoReturnable<Float> cir) {
        if (Timer.isActive()) {
            cir.setReturnValue(cir.getReturnValueF() * Timer.getMultiplier());
        }
    }
}
