package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.effect.StatusEffects;

public final class SpeedV2 extends Module {
    private final Setting multiplier = addAndReturn(Setting.number("Multiplier", 1.5, 1.0, 2.5, 0.1));
    private final Setting sprintOnly = addAndReturn(Setting.bool("SprintOnly", false));
    private final Setting pauseLiquids = addAndReturn(Setting.bool("PauseInLiquids", true));
    private final Setting pauseSneak = addAndReturn(Setting.bool("PauseWhileSneaking", true));

    public SpeedV2() {
        super("Speed V2", "Adjusts horizontal movement speed while walking", Category.MISC);
        setVietnamese("Speed V2", "Điều chỉnh tốc độ di chuyển ngang");
    }

    private Setting addAndReturn(Setting setting) { addSetting(setting); return setting; }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.options == null || mc.currentScreen != null) return;
        if (pauseLiquids.isEnabled() && mc.player.isInFluid()) return;
        if (pauseSneak.isEnabled() && mc.player.isSneaking()) return;
        if (sprintOnly.isEnabled() && !mc.player.isSprinting()) return;

        double forward = (mc.options.forwardKey.isPressed() ? 1 : 0)
                - (mc.options.backKey.isPressed() ? 1 : 0);
        double strafe = (mc.options.rightKey.isPressed() ? 1 : 0)
                - (mc.options.leftKey.isPressed() ? 1 : 0);
        double length = Math.hypot(forward, strafe);
        if (length < 1.0E-4) return;

        forward /= length;
        strafe /= length;
        double speed = 0.2873 * multiplier.getDoubleValue();
        if (mc.player.isSprinting()) speed *= 1.3;
        if (mc.player.hasStatusEffect(StatusEffects.SPEED)) {
            speed *= 1.0 + 0.2 * (mc.player.getStatusEffect(StatusEffects.SPEED).getAmplifier() + 1);
        }
        if (mc.player.hasStatusEffect(StatusEffects.SLOWNESS)) {
            speed /= 1.0 + 0.2 * (mc.player.getStatusEffect(StatusEffects.SLOWNESS).getAmplifier() + 1);
        }

        double yaw = Math.toRadians(mc.player.getYaw());
        double vx = (-Math.sin(yaw) * forward - Math.cos(yaw) * strafe) * speed;
        double vz = ( Math.cos(yaw) * forward - Math.sin(yaw) * strafe) * speed;
        mc.player.setVelocity(vx, mc.player.getVelocity().y, vz);
    }
}
