package abyss.client.mixin;

import abyss.client.module.pack.NoSwing;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class NoSwingClientMixin {
    @Inject(method = "swingHand(Lnet/minecraft/util/Hand;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$cancelClientSwing(Hand hand, CallbackInfo ci) {
        if ((Object)this instanceof ClientPlayerEntity && NoSwing.shouldCancelClientSwing()) ci.cancel();
    }
}
