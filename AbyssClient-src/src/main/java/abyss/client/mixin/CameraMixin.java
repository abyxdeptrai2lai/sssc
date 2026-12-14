package abyss.client.mixin;

import abyss.client.module.pack.CameraClip;
import abyss.client.module.pack.Freecam;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {
    @Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$clipToSpace(float desiredCameraDistance, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float> cir) {
        if (CameraClip.isActive() || Freecam.isActive()) {
            cir.setReturnValue(desiredCameraDistance);
        }
    }

    @Inject(method = "update", at = @At("TAIL"), require = 0)
    private void abyss$applyFreecamPosition(CallbackInfo ci) {
        if (!Freecam.isActive()) return;
        Freecam freecam = Freecam.getInstance();
        if (freecam == null) return;
        Vec3d position = freecam.getCamPos();
        if (position != null) {
            ((Camera) (Object) this).setPos(position);
        }
    }
}
