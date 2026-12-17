package abyss.client.mixin;

import abyss.client.modules.impl.Zoom;
import abyss.client.module.pack.FOVV2;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void abyss$getFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        FOVV2 fov = FOVV2.getInstance();
        if (fov != null && fov.isEnabled()) {
            cir.setReturnValue((float) fov.getFov());
        } else if (Zoom.isActive()) {
            cir.setReturnValue(10.0f);
        }
    }
}
