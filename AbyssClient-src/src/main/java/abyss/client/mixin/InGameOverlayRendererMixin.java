package abyss.client.mixin;

import abyss.client.module.pack.NoOverlay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    @Inject(method = "renderOverlays", at = @At("HEAD"), cancellable = true, require = 0)
    private static void abyss$renderOverlays(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        NoOverlay module = NoOverlay.getInstance();
        if (module != null && module.isEnabled() && module.shouldHideOverlays()) {
            ci.cancel();
        }
    }
}
