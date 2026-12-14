package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.EntityHitResult;
import java.util.Random;

public class TriggerBot extends Module {
    private final Setting hitRange = addAndReturn(Setting.number("HitRange", 4, 1, 7, 1));
    private final Setting critOnly = addAndReturn(Setting.bool("CritOnly", false));
    private final Setting reactionMs = addAndReturn(Setting.number("ReactionMs", 40, 0, 250, 10));
    private final Setting requireWeapon = addAndReturn(Setting.bool("RequireWeapon", false));
    private final Setting ignoreTeammates = addAndReturn(Setting.bool("IgnoreTeammates", true));
    private final Setting extraDelayMs = addAndReturn(Setting.number("ExtraDelayMs", 10, 0, 200, 5));
    private final Setting hitProbability = addAndReturn(Setting.number("HitProbabilityPct", 100, 20, 100, 5));
    private final Setting checkCritReady = addAndReturn(Setting.bool("CheckCritReady", true));
    private final Setting checkShieldBreak = addAndReturn(Setting.bool("CheckShieldBreak", false));
    private final Setting ignoreInvisible = addAndReturn(Setting.bool("IgnoreInvisible", true));
    private final Setting triggerFov = addAndReturn(Setting.number("TriggerFov", 18, 2, 60, 2));
    private final Setting triggerDelayTicks = addAndReturn(Setting.number("TriggerDelayTicks", 0, 0, 10, 1));

    private final Random random = new Random();
    private int targetTicks;
    private int cooldown;
    private java.util.UUID currentTarget;

    public TriggerBot() {
        super("TriggerBot", "Attacks a valid entity when it enters the crosshair", Category.PVP);
        setVietnamese("Tự đánh khi ngắm", "Tự đánh mục tiêu hợp lệ khi tâm ngắm hướng vào mục tiêu");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null
                || !(mc.crosshairTarget instanceof EntityHitResult hit)) {
            resetTarget();
            return;
        }

        Entity entity = hit.getEntity();
        if (!(entity instanceof LivingEntity target) || target == mc.player || !target.isAlive()) {
            resetTarget();
            return;
        }
        if (mc.player.squaredDistanceTo(target) > hitRange.getValue() * hitRange.getValue()) {
            resetTarget();
            return;
        }
        if (ignoreInvisible.isEnabled() && target.isInvisible()) {
            resetTarget();
            return;
        }
        if (ignoreTeammates.isEnabled() && target instanceof PlayerEntity player && player.isTeammate(mc.player)) {
            resetTarget();
            return;
        }
        if (requireWeapon.isEnabled() && !hasWeapon()) {
            resetTarget();
            return;
        }
        if (checkShieldBreak.isEnabled() && target instanceof PlayerEntity player && player.isBlocking()
                && !(mc.player.getMainHandStack().getItem() instanceof AxeItem)) {
            resetTarget();
            return;
        }

        double dx = target.getX() - mc.player.getX();
        double dz = target.getZ() - mc.player.getZ();
        float targetYaw = (float)(MathHelper.atan2(dz, dx) * 57.2957763671875) - 90.0f;
        if (Math.abs(MathHelper.wrapDegrees(targetYaw - mc.player.getYaw())) > triggerFov.getValue() * 0.5) {
            resetTarget();
            return;
        }

        boolean critReady = !mc.player.isOnGround() && mc.player.fallDistance > 0.0f;
        if ((critOnly.isEnabled() || checkCritReady.isEnabled()) && !critReady) {
            resetTarget();
            return;
        }

        if (!target.getUuid().equals(currentTarget)) {
            currentTarget = target.getUuid();
            targetTicks = 0;
        }
        targetTicks++;
        if (cooldown > 0) { cooldown--; return; }

        int requiredTicks = (reactionMs.getValue() + extraDelayMs.getValue() + 49) / 50
            + triggerDelayTicks.getValue();
        if (targetTicks <= requiredTicks) return;
        if (random.nextInt(100) >= hitProbability.getValue()) {
            cooldown = 1;
            return;
        }
        if (mc.player.getAttackCooldownProgress(0.5f) < 1.0f) return;

        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        cooldown = 1;
    }

    private boolean hasWeapon() {
        return mc.player.getMainHandStack().getItem() instanceof SwordItem
            || mc.player.getMainHandStack().getItem() instanceof AxeItem;
    }

    private void resetTarget() {
        currentTarget = null;
        targetTicks = 0;
        cooldown = 0;
    }
}
