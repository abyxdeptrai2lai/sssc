package abyss.client.mixin;

import abyss.client.module.pack.FastPlace;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class FastPlaceMixin {
    @Shadow private int itemUseCooldown;

    @Inject(method = "tick", at = @At("HEAD"))
    private void abyss$fastPlaceCooldown(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (FastPlace.shouldAccelerate(client)) {
            this.itemUseCooldown = Math.min(this.itemUseCooldown, FastPlace.getDelay());
        }
    }
}
