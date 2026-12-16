package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class Flight extends Module {
    public double horizontalSpeed = 1.05;
    public double verticalSpeed = 0.65;
    public boolean antiDrift = true;
    private boolean previousNoGravity;
    private boolean previousAllowFlying;
    private boolean previousFlying;

    public Flight() {
        super("Flight", "Smooth flight with speed and anti-drift options", Category.MISC);
    }

    @Override
    protected void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null) {
            previousNoGravity = mc.player.hasNoGravity();
            previousAllowFlying = mc.player.getAbilities().allowFlying;
            previousFlying = mc.player.getAbilities().flying;
            mc.player.setNoGravity(true);
            mc.player.fallDistance = 0.0f;
        }
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null) {
            mc.player.setNoGravity(previousNoGravity);
            mc.player.fallDistance = 0.0f;
            mc.player.getAbilities().allowFlying = previousAllowFlying;
            mc.player.getAbilities().flying = previousFlying;
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.currentScreen != null) {
            mc.player.setVelocity(0.0, 0.0, 0.0);
            return;
        }

        mc.player.setNoGravity(true);

        double forward = 0.0;
        double strafe = 0.0;
        double vertical = antiDrift ? 0.0 : mc.player.getVelocity().y;

        if (mc.options.forwardKey.isPressed()) forward += 1.0;
        if (mc.options.backKey.isPressed()) forward -= 1.0;
        if (mc.options.rightKey.isPressed()) strafe += 1.0;
        if (mc.options.leftKey.isPressed()) strafe -= 1.0;
        if (mc.options.jumpKey.isPressed()) vertical += verticalSpeed;
        if (mc.options.sneakKey.isPressed()) vertical -= verticalSpeed;

        double vx = 0.0;
        double vz = 0.0;
        double length = Math.hypot(forward, strafe);
        if (length > 0.0) {
            forward /= Math.max(1.0, length);
            strafe /= Math.max(1.0, length);
            double yawRad = Math.toRadians(mc.player.getYaw());
            double lookX = -Math.sin(yawRad);
            double lookZ = Math.cos(yawRad);
            double rightX = -Math.cos(yawRad);
            double rightZ = -Math.sin(yawRad);
            double speed = horizontalSpeed * (mc.options.sprintKey.isPressed() ? 1.45 : 1.0);
            vx = (lookX * forward + rightX * strafe) * speed;
            vz = (lookZ * forward + rightZ * strafe) * speed;
        }

        mc.player.setVelocity(vx, vertical, vz);
        mc.player.fallDistance = 0.0f;
        mc.player.setOnGround(false);
    }
}
