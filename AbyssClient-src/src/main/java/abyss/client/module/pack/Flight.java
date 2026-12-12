package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class Flight extends Module {
    public double horizontalSpeed = 1.05;
    public double verticalSpeed = 0.65;
    public boolean antiDrift = true;

    public Flight() {
        super("Flight", "Smooth flight with speed and anti-drift options", Category.MISC);
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null && !mc.player.getAbilities().creativeMode) {
            mc.player.getAbilities().flying = false;
            mc.player.getAbilities().allowFlying = false;
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.currentScreen != null) return;

        double forward = 0.0;
        double strafe = 0.0;
        double vy = antiDrift ? -0.02 : 0.0;

        if (mc.options.forwardKey.isPressed()) forward += 1.0;
        if (mc.options.backKey.isPressed()) forward -= 1.0;
        if (mc.options.rightKey.isPressed()) strafe += 1.0;
        if (mc.options.leftKey.isPressed()) strafe -= 1.0;
        if (mc.options.jumpKey.isPressed()) vy += verticalSpeed;
        if (mc.options.sneakKey.isPressed()) vy -= verticalSpeed;

        double vx = 0.0;
        double vz = 0.0;
        if (forward != 0.0 || strafe != 0.0) {
            double yawRad = Math.toRadians(mc.player.getYaw());
            double lookX = -Math.sin(yawRad);
            double lookZ = Math.cos(yawRad);
            double rightX = Math.cos(yawRad);
            double rightZ = Math.sin(yawRad);

            double len = Math.hypot(forward, strafe);
            double nf = forward / len;
            double ns = strafe / len;
            double spd = horizontalSpeed * (mc.options.sprintKey.isPressed() ? 1.45 : 1.0);

            vx = (lookX * nf + rightX * ns) * spd;
            vz = (lookZ * nf + rightZ * ns) * spd;
        }

        mc.player.setVelocity(vx, vy, vz);
        mc.player.fallDistance = 0.0f;
        mc.player.setOnGround(false);
    }
}
