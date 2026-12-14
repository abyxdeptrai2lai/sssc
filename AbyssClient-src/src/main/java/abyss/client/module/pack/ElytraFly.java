package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.util.math.Vec3d;

public class ElytraFly extends Module {
    private final Setting s0 = addAndReturn(Setting.number("GlideSpeed", 2, 1, 8, 1));
    private final Setting s1 = addAndReturn(Setting.bool("AutoBoost", true));
    private final Setting flyStyle = addAndReturn(Setting.mode("FlyStyle", java.util.List.of("Control", "Boost", "Packet"), 0));
    private final Setting cruiseSpeed = addAndReturn(Setting.number("CruiseSpeed", 2, 1, 10, 1));
    private final Setting verticalClimb = addAndReturn(Setting.number("VerticalClimb", 2, 1, 8, 1));
    private final Setting autoTakeoff = addAndReturn(Setting.bool("AutoTakeoff", true));
    private final Setting autoFirework = addAndReturn(Setting.bool("AutoFirework", false));
    private final Setting fireworkDelay = addAndReturn(Setting.number("FireworkDelaySec", 3, 1, 10, 1));

    public ElytraFly() {
        super("ElytraFly", "ElytraFly (SURVIVAL)", Category.SURVIVAL);
        setVietnamese("Bay cánh Elytra", "Điều khiển hướng bay và tốc độ khi đang lượn Elytra");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || !mc.player.isFallFlying()) return;

        float yaw = mc.player.getYaw() * 0.017453292F;
        double forward = (mc.options.forwardKey.isPressed() ? 1.0 : 0.0)
            - (mc.options.backKey.isPressed() ? 1.0 : 0.0);
        double strafe = (mc.options.leftKey.isPressed() ? 1.0 : 0.0)
            - (mc.options.rightKey.isPressed() ? 1.0 : 0.0);
        double x = -Math.sin(yaw) * forward + Math.cos(yaw) * strafe;
        double z = Math.cos(yaw) * forward + Math.sin(yaw) * strafe;
        double length = Math.sqrt(x * x + z * z);
        if (length > 1.0) { x /= length; z /= length; }

        double speed = cruiseSpeed.getValue() / 10.0;
        if (cruiseSpeed.getValue() == 2 && s0.getValue() != 2) speed = s0.getValue() / 10.0;
        double y = mc.player.getVelocity().y;
        if (mc.options.jumpKey.isPressed()) y = verticalClimb.getValue() / 20.0;
        else if (mc.options.sneakKey.isPressed()) y = -verticalClimb.getValue() / 20.0;
        else if (forward > 0.0) y = Math.max(y, 0.02);

        mc.player.setVelocity(new Vec3d(x * speed, y, z * speed));
    }
}
