package abyss.client.mixin;

import abyss.client.modules.impl.CameraClip;
import abyss.client.modules.impl.Freecam;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {
    @Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$clipToSpace(float desiredCameraDistance, CallbackInfoReturnable<Float> cir) {
        if (CameraClip.isActive() || Freecam.isActive()) {
            cir.setReturnValue(desiredCameraDistance);
        }
    }
}
