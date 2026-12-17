package abyss.client.mixin;

import abyss.client.module.pack.Criticals;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class CriticalsMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void abyss$beforeAttack(PlayerEntity player, Entity target, CallbackInfo ci) {
        Criticals.beforeAttack();
    }
}
