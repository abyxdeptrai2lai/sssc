package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class ElytraFly extends Module {
    private final Setting glideSpeed = addAndReturn(Setting.number("GlideSpeed", 2.0, 1.0, 8.0, 0.5));
    private final Setting autoBoost = addAndReturn(Setting.bool("AutoBoost", true));
    private final Setting flyStyle = addAndReturn(Setting.mode("FlyStyle", List.of("Control", "Boost"), 0));
    private final Setting cruiseSpeed = addAndReturn(Setting.number("CruiseSpeed", 2.0, 1.0, 10.0, 0.5));
    private final Setting verticalClimb = addAndReturn(Setting.number("VerticalClimb", 2.0, 1.0, 8.0, 0.5));
    private final Setting autoTakeoff = addAndReturn(Setting.bool("AutoTakeoff", true));
    private final Setting autoFirework = addAndReturn(Setting.bool("AutoFirework", false));
    private final Setting fireworkDelay = addAndReturn(Setting.number("FireworkDelaySec", 3.0, 1.0, 10.0, 0.5));
    private long lastFireworkUseMs;

    public ElytraFly() {
        super("ElytraFly", "Elytra flight control and glide boost", Category.SURVIVAL);
        setVietnamese("Bay cánh Elytra", "Điều khiển tốc độ lượn, leo cao và tự cất cánh");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) return;

        if (autoTakeoff.isEnabled() && !mc.player.isFallFlying() && !mc.player.isOnGround()
                && mc.player.fallDistance > 0.5f
                && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
                && mc.player.checkFallFlying()) {
            mc.player.startFallFlying();
        }
        if (!mc.player.isFallFlying()) return;

        double forward = (mc.options.forwardKey.isPressed() ? 1.0 : 0.0)
            - (mc.options.backKey.isPressed() ? 1.0 : 0.0);
        double strafe = (mc.options.rightKey.isPressed() ? 1.0 : 0.0)
            - (mc.options.leftKey.isPressed() ? 1.0 : 0.0);
        double length = Math.hypot(forward, strafe);
        if (length > 1.0) { forward /= length; strafe /= length; }

        double yaw = Math.toRadians(mc.player.getYaw());
        double lookX = -Math.sin(yaw);
        double lookZ = Math.cos(yaw);
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        double speed = Math.max(glideSpeed.getDoubleValue(), cruiseSpeed.getDoubleValue()) * 0.25;
        String style = flyStyle.getMode();
        if (autoBoost.isEnabled() || "Boost".equalsIgnoreCase(style)) speed *= 1.15;

        Vec3d current = mc.player.getVelocity();
        double vx = current.x;
        double vz = current.z;
        if (length > 0.0) {
            vx = (lookX * forward + rightX * strafe) * speed;
            vz = (lookZ * forward + rightZ * strafe) * speed;
        }

        double vy = current.y;
        if (mc.options.jumpKey.isPressed()) vy = verticalClimb.getDoubleValue() * 0.08;
        else if (mc.options.sneakKey.isPressed()) vy = -verticalClimb.getDoubleValue() * 0.08;
        mc.player.setVelocity(vx, vy, vz);
        mc.player.fallDistance = 0.0f;

        long now = System.currentTimeMillis();
        if (autoFirework.isEnabled() && mc.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)
                && now - lastFireworkUseMs >= (long)(fireworkDelay.getDoubleValue() * 1000.0)) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            lastFireworkUseMs = now;
        }
    }
}
