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
    @Inject(method = "renderFireOverlay(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/util/math/MatrixStack;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void abyss$hideFireOverlay(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        if (NoOverlay.hideFire()) ci.cancel();
    }

    @Inject(method = "renderUnderwaterOverlay(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/util/math/MatrixStack;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void abyss$hideWaterOverlay(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        if (NoOverlay.hideWater()) ci.cancel();
    }
}
