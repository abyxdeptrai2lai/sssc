package abyss.client.mixin;

import abyss.client.module.pack.NoOverlay;
import abyss.client.modules.impl.Zoom;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.item.ItemStack;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void abyss$getFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        if (Zoom.isActive()) {
            cir.setReturnValue(10.0);
        }
    }

    @Inject(method = "renderNausea", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$hideNausea(DrawContext context, float distortionStrength, CallbackInfo ci) {
        NoOverlay module = NoOverlay.getInstance();
        if (module != null && module.isEnabled() && module.hideNausea()) {
            ci.cancel();
        }
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$hideHurtCamera(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        NoOverlay module = NoOverlay.getInstance();
        if (module != null && module.isEnabled() && module.hideHurtCam()) {
            ci.cancel();
        }
    }

    @Inject(method = "showFloatingItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$hideTotemPop(ItemStack floatingItem, CallbackInfo ci) {
        NoOverlay module = NoOverlay.getInstance();
        if (module != null && module.isEnabled()
                && module.hideTotemPop() && floatingItem.isOf(Items.TOTEM_OF_UNDYING)) {
            ci.cancel();
        }
    }
}
