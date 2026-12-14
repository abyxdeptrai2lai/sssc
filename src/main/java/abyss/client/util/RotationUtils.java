package abyss.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class RotationUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static float[] getRotations(Entity target) {
        if (mc.player == null || target == null) return new float[]{0f, 0f};
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d targetPos = target.getPos().add(0, target.getHeight() * 0.65, 0);
        Vec3d diff = targetPos.subtract(eyePos);
        double horiz = Math.hypot(diff.x, diff.z);
        float yaw = (float) Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(diff.y, horiz));
        return new float[]{
            mc.player.getYaw() + wrapDegrees(yaw - mc.player.getYaw()),
            mc.player.getPitch() + wrapDegrees(pitch - mc.player.getPitch())
        };
    }

    public static float wrapDegrees(float degrees) {
        degrees %= 360.0f;
        if (degrees >= 180.0f) degrees -= 360.0f;
        if (degrees < -180.0f) degrees += 360.0f;
        return degrees;
    }
}
