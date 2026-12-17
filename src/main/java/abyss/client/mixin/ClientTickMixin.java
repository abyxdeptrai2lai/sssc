package abyss.client.mixin;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class ClientTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void abyss$onClientTick(CallbackInfo ci) {
        MinecraftClient mc = (MinecraftClient) (Object) this;
        if (mc.player == null || mc.world == null) return;

        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module == null || !module.isEnabled()) continue;
            try {
                module.onTick();
            } catch (Throwable ignored) {
                // Keep one module failure from stopping the client tick.
            }
        }
    }
}
