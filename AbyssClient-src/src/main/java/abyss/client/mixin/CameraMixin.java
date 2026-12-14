package abyss.client.mixin;

import abyss.client.module.pack.CameraClip;
import abyss.client.module.pack.Freecam;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setPos(Vec3d pos);

    @Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$clipToSpace(float desiredCameraDistance, CallbackInfoReturnable<Float> cir) {
        CameraClip cameraClip = CameraClip.getInstance();
        if (desiredCameraDistance > 0.0F && cameraClip != null && cameraClip.isEnabled()
                && cameraClip.isClipF5Enabled() && cameraClip.shouldIgnoreBlocks()) {
            cir.setReturnValue(cameraClip.getCameraDistance());
            return;
        }
        if (Freecam.isActive()) {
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
            this.setPos(position);
        }
    }
}