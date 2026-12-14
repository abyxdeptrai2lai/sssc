package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public class Speed extends Module {
    private final Setting speedBoost = addAndReturn(Setting.number("SpeedBoost", 2, 1, 8, 1));
    private final Setting autoJump = addAndReturn(Setting.bool("AutoJump", true));
    private final Setting moveMode = addAndReturn(Setting.mode("MoveMode", List.of("Strafe", "Vanilla", "Bhop"), 0));
    private final Setting keepSprint = addAndReturn(Setting.bool("KeepSprint", true));
    private final Setting inWater = addAndReturn(Setting.bool("InWater", false));
    private final Setting whenSneaking = addAndReturn(Setting.bool("WhenSneaking", false));
    private final Setting multiplierPct = addAndReturn(Setting.number("MultiplierPct", 125, 100, 250, 5));
    private final Setting strafeStrength = addAndReturn(Setting.number("StrafeStrength", 80, 10, 100, 5));

    public Speed() {
        super("Speed", "Applies a bounded directional movement speed multiplier", Category.SURVIVAL);
        setVietnamese("Tăng tốc chạy", "Tăng tốc theo hướng di chuyển mà không nhân vận tốc lặp vô hạn");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.options == null) return;
        if (mc.player.isTouchingWater() && !inWater.isEnabled()) return;
        if (mc.player.isSneaking() && !whenSneaking.isEnabled()) return;

        double forward = mc.player.forwardSpeed;
        double sideways = mc.player.sidewaysSpeed;
        if (Math.abs(forward) < 0.001 && Math.abs(sideways) < 0.001) return;

        if (keepSprint.isEnabled()) mc.player.setSprinting(true);
        String mode = moveMode.formatValue();
        if ((autoJump.isEnabled() || "Bhop".equalsIgnoreCase(mode)) && mc.player.isOnGround()) {
            mc.player.jump();
        }

        float yaw = mc.player.getYaw() * 0.017453292F;
        double x = -Math.sin(yaw) * forward + Math.cos(yaw) * sideways;
        double z = Math.cos(yaw) * forward + Math.sin(yaw) * sideways;
        double length = Math.sqrt(x * x + z * z);
        if (length < 0.001) return;
        x /= length;
        z /= length;

        double multiplier = multiplierPct.getValue() / 100.0;
        multiplier *= 1.0 + speedBoost.getValue() * 0.03;
        if ("Strafe".equalsIgnoreCase(mode) || "Bhop".equalsIgnoreCase(mode)) {
            multiplier *= strafeStrength.getValue() / 80.0;
        }
        double baseSpeed = mc.player.isSprinting() ? 0.13 : 0.10;
        double targetSpeed = Math.min(0.65, baseSpeed * multiplier);
        Vec3d velocity = mc.player.getVelocity();
        mc.player.setVelocity(x * targetSpeed, velocity.y, z * targetSpeed);
    }
}
