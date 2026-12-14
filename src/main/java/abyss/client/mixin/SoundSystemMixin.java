package abyss.client.mixin;

import abyss.client.module.pack.SoundFilter;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundSystem.class)
public class SoundSystemMixin {
    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$filterSound(SoundInstance sound, CallbackInfo ci) {
        if (SoundFilter.shouldMute(sound)) ci.cancel();
    }

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;I)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$filterDelayedSound(SoundInstance sound, int delay, CallbackInfo ci) {
        if (SoundFilter.shouldMute(sound)) ci.cancel();
    }
}
