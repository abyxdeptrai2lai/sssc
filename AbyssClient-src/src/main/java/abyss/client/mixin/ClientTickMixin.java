package abyss.client.mixin;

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
        if (mc.player == null || mc.world == null) {
            return;
        }

        // Keep one centralized tick path. ModuleManager isolates module exceptions
        // so a broken optional module cannot prevent the remaining modules ticking.
        ModuleManager.getInstance().tickEnabledModules();
    }
}
