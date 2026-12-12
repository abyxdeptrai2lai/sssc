package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public class Speed extends Module {
    private final Setting speedBoostSetting = addAndReturn(Setting.number("SpeedBoost", 2, 1, 8, 1));
    private final Setting autoJumpSetting = addAndReturn(Setting.bool("AutoJump", true));
    private final Setting moveModeSetting = addAndReturn(Setting.mode("MoveMode", List.of("Strafe", "Vanilla", "Bhop"), 0));
    private final Setting keepSprintSetting = addAndReturn(Setting.bool("KeepSprint", true));

    public Speed() {
        super("Speed", "Strafe & Bhop movement controller inspired by Meteor/Wurst", Category.SURVIVAL);
        addSetting(Setting.mode("Mode", java.util.List.of("Strafe", "Bhop", "Vanilla"), 0));
        addSetting(Setting.bool("SprintKeep", true));
        addSetting(Setting.bool("InWater", false));
        addSetting(Setting.bool("WhenSneaking", false));
        addSetting(Setting.number("MultiplierPct", 125, 100, 250, 5));
        addSetting(Setting.number("StrafeStrength", 80, 10, 100, 5));
        setVietnamese("Tăng tốc chạy", "Điều khiển tốc độ di chuyển mượt theo kiểu Strafe / Bhop");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) return;
        boolean moving = mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
        if (!moving || mc.player.isSneaking() || mc.player.isTouchingWater()) return;

        if (keepSprintSetting.isEnabled()) {
            mc.player.setSprinting(true);
        }

        String mode = moveModeSetting.formatValue();
        if ((autoJumpSetting.isEnabled() || "Bhop".equalsIgnoreCase(mode)) && mc.player.isOnGround()) {
            mc.player.jump();
        }

        double boost = 1.0 + (speedBoostSetting.getValue() * 0.055);
        Vec3d vel = mc.player.getVelocity();
        if ("Strafe".equalsIgnoreCase(mode) || "Bhop".equalsIgnoreCase(mode)) {
            mc.player.setVelocity(vel.x * boost, vel.y, vel.z * boost);
        } else {
            mc.player.setVelocity(vel.x * (1.0 + speedBoostSetting.getValue() * 0.03), vel.y, vel.z * (1.0 + speedBoostSetting.getValue() * 0.03));
        }
    }
}
