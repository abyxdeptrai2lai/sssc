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
        if (!moving) return;
        Setting inWater = getSetting("InWater");
        if ((mc.player.isTouchingWater() || mc.player.isSubmergedInWater())
                && (inWater == null || !inWater.isEnabled())) return;
        Setting whenSneaking = getSetting("WhenSneaking");
        if (mc.player.isSneaking() && (whenSneaking == null || !whenSneaking.isEnabled())) return;

        if (keepSprintSetting.isEnabled()) mc.player.setSprinting(true);
        String mode = moveModeSetting.getMode();
        Setting modeAlias = getSetting("Mode");
        if (modeAlias != null && !"Strafe".equalsIgnoreCase(modeAlias.getMode())) {
            mode = modeAlias.getMode();
        }
        if (("Bhop".equalsIgnoreCase(mode) || autoJumpSetting.isEnabled()) && mc.player.isOnGround()) {
            mc.player.jump();
        }
        Setting pct = getSetting("MultiplierPct");
        Setting strength = getSetting("StrafeStrength");
        double multiplier = pct == null ? 1.0 : Math.max(1.0, pct.getDoubleValue() / 100.0);
        double blend = strength == null ? 1.0 : Math.max(0.1, Math.min(1.0, strength.getDoubleValue() / 100.0));
        multiplier = 1.0 + (multiplier - 1.0) * blend;
        if ("Vanilla".equalsIgnoreCase(mode)) {
            multiplier = Math.max(multiplier, 1.0 + speedBoostSetting.getDoubleValue() * 0.025);
        }
        Vec3d vel = mc.player.getVelocity();
        double horizontalSpeed = Math.hypot(vel.x, vel.z);
        double cap = Math.max(0.12, Math.min(0.55,
            0.13 * speedBoostSetting.getDoubleValue() * multiplier));
        if (horizontalSpeed > 1.0E-4) {
            double nextSpeed = Math.min(cap, horizontalSpeed * multiplier);
            double scale = nextSpeed / horizontalSpeed;
            mc.player.setVelocity(vel.x * scale, vel.y, vel.z * scale);
        }
    }
}
