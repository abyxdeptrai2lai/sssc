package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.MinecraftClient;

public final class FlightV2 extends Module {
    private final Setting horizontal = addAndReturn(Setting.number("HorizontalSpeed", 0.8, 0.1, 3.0, 0.1));
    private final Setting vertical = addAndReturn(Setting.number("VerticalSpeed", 0.5, 0.1, 2.0, 0.1));
    private final Setting sprintBoost = addAndReturn(Setting.bool("SprintBoost", true));
    private boolean oldNoGravity;

    public FlightV2() {
        super("Flight V2", "Client-side directional flight controls", Category.MISC);
        setVietnamese("Flight V2", "Bay theo hướng di chuyển, có chỉnh tốc độ ngang và dọc");
    }

    private Setting addAndReturn(Setting setting) { addSetting(setting); return setting; }

    @Override
    protected void onEnable() {
        if (mc.player != null) {
            oldNoGravity = mc.player.hasNoGravity();
            mc.player.setNoGravity(true);
            mc.player.fallDistance = 0;
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.options == null) return;
        mc.player.setNoGravity(true);
        if (mc.currentScreen != null) {
            mc.player.setVelocity(0, 0, 0);
            return;
        }

        double forward = (mc.options.forwardKey.isPressed() ? 1 : 0)
                - (mc.options.backKey.isPressed() ? 1 : 0);
        double strafe = (mc.options.rightKey.isPressed() ? 1 : 0)
                - (mc.options.leftKey.isPressed() ? 1 : 0);
        double length = Math.hypot(forward, strafe);
        double vx = 0, vz = 0;
        if (length > 0) {
            forward /= length;
            strafe /= length;
            double yaw = Math.toRadians(mc.player.getYaw());
            double speed = horizontal.getDoubleValue()
                    * (sprintBoost.isEnabled() && mc.options.sprintKey.isPressed() ? 1.35 : 1.0);
            vx = (-Math.sin(yaw) * forward - Math.cos(yaw) * strafe) * speed;
            vz = ( Math.cos(yaw) * forward - Math.sin(yaw) * strafe) * speed;
        }

        double vy = (mc.options.jumpKey.isPressed() ? vertical.getDoubleValue() : 0)
                - (mc.options.sneakKey.isPressed() ? vertical.getDoubleValue() : 0);
        mc.player.setVelocity(vx, vy, vz);
        mc.player.fallDistance = 0;
    }

    @Override
    protected void onDisable() {
        if (mc.player != null) {
            mc.player.setNoGravity(oldNoGravity);
            mc.player.fallDistance = 0;
            mc.player.setVelocity(mc.player.getVelocity().x, 0, mc.player.getVelocity().z);
        }
    }
}
