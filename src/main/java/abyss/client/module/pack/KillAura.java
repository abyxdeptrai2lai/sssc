package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class KillAura extends Module {
    private final Setting pvpVersionSetting = addAndReturn(Setting.mode("PvPVersion", List.of("1.8.9 - 1.9", "1.16.5 - 1.21"), 1));
    private final Setting modeSetting = addAndReturn(Setting.mode("Mode", List.of("Single", "Switch", "Legit"), 0));
    private final Setting onlySwordSetting = addAndReturn(Setting.bool("OnlySword", false));
    private final Setting onlyWeaponSetting = addAndReturn(Setting.bool("OnlyWeapon", false));
    private final Setting fovSetting = addAndReturn(Setting.number("FOV", 120, 15, 360, 15));
    private final Setting aimOnlySetting = addAndReturn(Setting.bool("AimOnly", true));
    private final Setting swingSetting = addAndReturn(Setting.bool("Swing", true));
    private final Setting minDelaySetting = addAndReturn(Setting.number("MinDelay", 2, 0, 30, 1));
    private final Setting maxDelaySetting = addAndReturn(Setting.number("MaxDelay", 6, 1, 40, 1));
    private final Setting randomDelaySetting = addAndReturn(Setting.bool("RandomDelay", true));
    private final Setting rangeSetting = addAndReturn(Setting.number("Range", 4, 1, 10, 1));

    private final Random rng = new Random();
    private int cooldown = 0;

        private final Setting extraSet0_130 = addAndReturn(Setting.mode("SwingMode", java.util.List.of("Normal", "Silent", "None"), 0));
    private final Setting extraSet1_1883 = addAndReturn(Setting.bool("CritOnly", false));
    private final Setting extraSet2_3798 = addAndReturn(Setting.bool("SmartTarget", true));
    private final Setting extOpt_0_7842;
    private final Setting extOpt_1_9811;
    private final Setting extOpt_2_2414;
    private final Setting extOpt_3_26;
    private final Setting extOpt_4_5613;
    private final Setting extOpt_5_5544;
    private final Setting modCustomOpt_0_2465;
    private final Setting modCustomOpt_1_7091;
    private final Setting modCustomOpt_2_5852;
    private final Setting modCustomOpt_3_8572;
    private final Setting modCustomOpt_4_8986;
    private final Setting modCustomOpt_5_2236;
public KillAura() {
        super("KillAura", "Auto attack with 1.8.9-1.9 and 1.16.5-1.21 modes", Category.PVP);
        addSetting(Setting.mode("WeaponFilter", java.util.List.of("Any", "SwordOnly", "AxeOnly", "SwordOrAxe"), 0));
        addSetting(Setting.bool("AttackPlayers", true));
        addSetting(Setting.bool("AttackHostiles", true));
        addSetting(Setting.bool("AttackPassives", false));
        addSetting(Setting.bool("IgnoreInvisible", false));
        addSetting(Setting.bool("IgnoreNamed", false));
        addSetting(Setting.bool("AutoBlockShield", false));
        addSetting(Setting.number("HitChancePct", 100, 10, 100, 5));
        addSetting(Setting.number("RandomDelayMs", 15, 0, 150, 5));
        addSetting(Setting.mode("Priority", java.util.List.of("Distance", "Health", "Angle"), 0));
        addSetting(Setting.mode("RotationMode", java.util.List.of("None", "Normal", "Smooth"), 0));
        addSetting(Setting.bool("RaytraceCheck", true));
        addSetting(Setting.bool("OnlyCriticals", false));
        addSetting(Setting.bool("PauseOnEat", true));
        addSetting(Setting.bool("PauseOnMine", true));
        addSetting(Setting.number("MaxTargets", 1, 1, 6, 1));
        addSetting(Setting.number("FovLimit", 180, 15, 180, 5));
        this.modCustomOpt_0_2465 = addAndReturn(Setting.mode("AttackStyle", java.util.List.of("Legit", "Silent", "Packet"), 0));
        this.modCustomOpt_1_7091 = addAndReturn(Setting.bool("StopOnEat", true));
        this.modCustomOpt_2_5852 = addAndReturn(Setting.bool("StopOnBlock", false));
        this.modCustomOpt_3_8572 = addAndReturn(Setting.bool("ArmorBreakCheck", true));
        this.modCustomOpt_4_8986 = addAndReturn(Setting.number("MaxTargetsPerTick", 1, 1, 5, 1));
        this.modCustomOpt_5_2236 = addAndReturn(Setting.number("JitterYaw", 2, 0, 15, 1));
        this.extOpt_0_7842 = addAndReturn(Setting.mode("TargetPriority", java.util.List.of("Distance", "Health", "Angle"), 0));
        this.extOpt_1_9811 = addAndReturn(Setting.bool("CheckWalls", false));
        this.extOpt_2_2414 = addAndReturn(Setting.bool("RotateAim", false));
        this.extOpt_3_26 = addAndReturn(Setting.number("RotateSpeed", 35, 5, 100, 5));
        this.extOpt_4_5613 = addAndReturn(Setting.bool("DisableOnDeath", true));
        this.extOpt_5_5544 = addAndReturn(Setting.bool("OnlyPlayers", false));
        setVietnamese("Tự động đánh", "Đánh 1.8.9-1.9 hoặc 1.16.5-1.21 với đầy đủ tùy chọn góc nhìn và độ trễ");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    private boolean isWeaponAllowed(ItemStack held) {
        if (held == null || held.isEmpty()) return false;
        if (onlySwordSetting.isEnabled()) return held.getItem() instanceof SwordItem;
        if (onlyWeaponSetting.isEnabled()) return held.getItem() instanceof SwordItem || held.getItem() instanceof AxeItem;
        return true;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if ((onlySwordSetting.isEnabled() || onlyWeaponSetting.isEnabled()) && !isWeaponAllowed(mc.player.getMainHandStack())) {
            return;
        }
        boolean isLegacy189 = "1.8.9 - 1.9".equalsIgnoreCase(pvpVersionSetting.getMode());
        if (!isLegacy189 && mc.player.getAttackCooldownProgress(0.5f) < 0.92f) {
            return;
        }

        double maxRange = rangeSetting.getValue();
        double maxFov = fovSetting.getValue();
        boolean requireAim = aimOnlySetting.isEnabled();

        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !e.isAlive() || !(e instanceof LivingEntity target)) continue;
            if (mc.player.distanceTo(target) > maxRange) continue;
            double angleDiff = angleToEntity(target);
            if (angleDiff > maxFov / 2.0) continue;
            if (requireAim && angleDiff > 12.0) continue;

            mc.interactionManager.attackEntity(mc.player, target);
            if (swingSetting.isEnabled()) mc.player.swingHand(Hand.MAIN_HAND);
            cooldown = computeNextDelay(isLegacy189);
            if (!"Switch".equalsIgnoreCase(modeSetting.getMode())) break;
        }
    }

    private int computeNextDelay(boolean isLegacy189) {
        int minD = Math.max(0, minDelaySetting.getValue());
        int maxD = Math.max(minD, maxDelaySetting.getValue());
        if (isLegacy189 && minD > 2) {
            minD = 1;
            maxD = Math.max(2, Math.min(maxD, 4));
        }
        if (!randomDelaySetting.isEnabled() || minD == maxD) return minD;
        return minD + rng.nextInt(maxD - minD + 1);
    }

    private double angleToEntity(LivingEntity target) {
        if (mc.player == null) return 180.0;
        Vec3d eye = mc.player.getEyePos();
        Vec3d center = target.getBoundingBox().getCenter();
        double dx = center.x - eye.x;
        double dy = center.y - eye.y;
        double dz = center.z - eye.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float) (MathHelper.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        float targetPitch = (float) (-(MathHelper.atan2(dy, horiz) * (180.0 / Math.PI)));
        float yawDelta = Math.abs(MathHelper.wrapDegrees(targetYaw - mc.player.getYaw()));
        float pitchDelta = Math.abs(MathHelper.wrapDegrees(targetPitch - mc.player.getPitch()));
        return Math.sqrt(yawDelta * yawDelta + pitchDelta * pitchDelta);
    }
}
