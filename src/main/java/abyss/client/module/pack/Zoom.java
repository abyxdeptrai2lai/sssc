package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class Zoom extends Module {
    private static Zoom instance;

    private final Setting zoomFactorPctSetting = addAndReturn(Setting.number("ZoomFactorPct", 25, 10, 80, 5));
    private final Setting smoothCameraSetting = addAndReturn(Setting.bool("SmoothCamera", true));
    private final Setting mouseWheelAdjustSetting = addAndReturn(Setting.bool("MouseWheelAdjust", true));

    private boolean holdingB = false;
    private double dynamicFactor = 0.25;
    private double currentMultiplier = 1.0;
    private boolean savedSmoothCamera = false;
    private boolean modifiedSmoothCamera = false;

    public Zoom() {
        super("Zoom", "Hold B to zoom in smoothly (adjust with scroll wheel)", Category.ESP);
        setVietnamese("Phóng to (Đè B)", "Đè giữ phím B để phóng to góc nhìn, thả phím để thoát");
        instance = this;
    }

    public static Zoom getInstance() {
        return instance;
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    public void onScroll(double verticalAmount) {
        if (!isZoomActive() || !mouseWheelAdjustSetting.isEnabled()) return;
        dynamicFactor = MathHelper.clamp(dynamicFactor - verticalAmount * 0.04, 0.05, 0.85);
    }

    public boolean isZoomActive() {
        if (!isEnabled() || mc == null || mc.player == null || mc.currentScreen != null || mc.getWindow() == null) {
            return false;
        }
        long handle = mc.getWindow().getHandle();
        return GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_B) == GLFW.GLFW_PRESS;
    }

    public float getFovMultiplier(float original) {
        double targetMult;
        if (isZoomActive()) {
            double baseFactor = zoomFactorPctSetting.getValue() / 100.0;
            if (!holdingB) {
                holdingB = true;
                dynamicFactor = MathHelper.clamp(baseFactor, 0.05, 0.85);
                applySmoothCameraIfNeeded(true);
            }
            targetMult = MathHelper.clamp(dynamicFactor, 0.05, 0.95);
        } else {
            if (holdingB) {
                holdingB = false;
                restoreSmoothCameraIfNeeded();
            }
            targetMult = 1.0;
        }

        currentMultiplier = MathHelper.lerp(0.35, currentMultiplier, targetMult);
        if (Math.abs(currentMultiplier - 1.0) < 0.001 && !isZoomActive()) {
            currentMultiplier = 1.0;
            return original;
        }
        return (float) (original * currentMultiplier);
    }

    private void applySmoothCameraIfNeeded(boolean enable) {
        if (!enable || !smoothCameraSetting.isEnabled() || mc == null || mc.options == null) return;
        if (!modifiedSmoothCamera) {
            savedSmoothCamera = mc.options.smoothCameraEnabled;
            mc.options.smoothCameraEnabled = true;
            modifiedSmoothCamera = true;
        }
    }

    private void restoreSmoothCameraIfNeeded() {
        if (modifiedSmoothCamera && mc != null && mc.options != null) {
            mc.options.smoothCameraEnabled = savedSmoothCamera;
        }
        modifiedSmoothCamera = false;
    }

    @Override
    protected void onDisable() {
        holdingB = false;
        currentMultiplier = 1.0;
        restoreSmoothCameraIfNeeded();
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.currentScreen != null || mc.getWindow() == null) {
            if (holdingB) {
                holdingB = false;
                restoreSmoothCameraIfNeeded();
            }
            return;
        }
        long handle = mc.getWindow().getHandle();
        boolean pressed = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_B) == GLFW.GLFW_PRESS;
        if (pressed && !holdingB) {
            holdingB = true;
            dynamicFactor = MathHelper.clamp(zoomFactorPctSetting.getValue() / 100.0, 0.05, 0.85);
            applySmoothCameraIfNeeded(true);
        } else if (!pressed && holdingB) {
            holdingB = false;
            restoreSmoothCameraIfNeeded();
        }
    }
}
