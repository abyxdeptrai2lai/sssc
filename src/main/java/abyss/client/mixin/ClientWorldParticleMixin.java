package abyss.client.mixin;

import abyss.client.module.pack.NoOverlay;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
public abstract class ClientWorldParticleMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$hideTotemParticles(ParticleEffect effect, double x, double y, double z,
                                          double velocityX, double velocityY, double velocityZ,
                                          CallbackInfo ci) {
        if (effect == ParticleTypes.TOTEM_OF_UNDYING && NoOverlay.hideTotemPopAnimation()) {
            ci.cancel();
        }
    }
}
