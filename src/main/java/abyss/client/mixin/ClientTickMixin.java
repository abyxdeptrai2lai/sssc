package abyss.client.mixin;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.util.AbyssModuleRuntime;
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
        if (mc.player == null || mc.world == null) {
            try { AbyssModuleRuntime.tickDisconnected(mc); } catch (Throwable ignored) {}
            return;
        }

        for (Module mod : ModuleManager.getInstance().getModules()) {
            if (mod == null || !mod.isEnabled()) continue;
            try {
                mod.onTick();
            } catch (Throwable ignored) {
                // One broken module must not prevent the remaining modules from ticking.
            }
        }
        try {
            AbyssModuleRuntime.tick();
        } catch (Throwable ignored) {
            // Keep the client tick alive if an optional module hook fails.
        }
    }
}
