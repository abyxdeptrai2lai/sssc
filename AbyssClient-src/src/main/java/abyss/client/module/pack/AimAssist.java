package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.util.List;

public class AimAssist extends Module {
    private final Setting aimFov = addAndReturn(Setting.number("AimFov", 90, 15, 180, 15));
    private final Setting aimPart = addAndReturn(Setting.mode("AimPart", List.of("Chest", "Head", "Eyes", "Closest"), 0));
    private final Setting horizontalSpeed = addAndReturn(Setting.number("HorizontalAimSpeed", 6, 1, 25, 1));
    private final Setting verticalSpeed = addAndReturn(Setting.number("VerticalAimSpeed", 4, 1, 25, 1));
    private final Setting requireWeapon = addAndReturn(Setting.bool("RequireWeapon", true));
    private final Setting clickAimOnly = addAndReturn(Setting.bool("ClickAimOnly", false));
    private final Setting checkLineOfSight = addAndReturn(Setting.bool("CheckLineOfSight", true));

    public AimAssist() {
        super("AimAssist", "Smoothly assists aim toward the nearest valid player", Category.PVP);
        setVietnamese("Hỗ trợ ngắm", "Hỗ trợ chỉnh tâm ngắm về người chơi hợp lệ trong góc nhìn");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.options == null) return;
        if (clickAimOnly.isEnabled() && !mc.options.attackKey.isPressed()) return;
        if (requireWeapon.isEnabled() && !hasWeapon()) return;

        PlayerEntity target = null;
        double bestAngle = aimFov.getValue();
        double bestDistance = Double.MAX_VALUE;

        for (PlayerEntity candidate : mc.world.getPlayers()) {
            if (candidate == mc.player || !candidate.isAlive() || candidate.isSpectator()) continue;
            for (Module module : ModuleManager.getInstance().getModules()) {
                if (module instanceof AntiBot antiBot && antiBot.isBot(candidate)) {
                    candidate = null;
                    break;
                }
            }
            if (candidate == null) continue;
            if (checkLineOfSight.isEnabled() && !mc.player.canSee(candidate)) continue;

            Vec3d point = getAimPoint(candidate);
            double dx = point.x - mc.player.getX();
            double dy = point.y - mc.player.getEyeY();
            double dz = point.z - mc.player.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            if (horizontal < 0.001) continue;

            float targetYaw = (float)(MathHelper.atan2(dz, dx) * 57.2957763671875) - 90.0f;
            double angle = Math.abs(MathHelper.wrapDegrees(targetYaw - mc.player.getYaw()));
            double distance = mc.player.squaredDistanceTo(candidate);
            if (angle <= aimFov.getValue() * 0.5 && (angle < bestAngle || (Math.abs(angle - bestAngle) < 0.001 && distance < bestDistance))) {
                bestAngle = angle;
                bestDistance = distance;
                target = candidate;
            }
        }

        if (target == null) return;
        Vec3d point = getAimPoint(target);
        double dx = point.x - mc.player.getX();
        double dy = point.y - mc.player.getEyeY();
        double dz = point.z - mc.player.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float)(MathHelper.atan2(dz, dx) * 57.2957763671875) - 90.0f;
        float targetPitch = (float)(-MathHelper.atan2(dy, horizontal) * 57.2957763671875);

        float yawDelta = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
        float pitchDelta = MathHelper.wrapDegrees(targetPitch - mc.player.getPitch());
        float yawFactor = Math.min(1.0f, (float)horizontalSpeed.getValue() / 25.0f);
        float pitchFactor = Math.min(1.0f, (float)verticalSpeed.getValue() / 25.0f);
        mc.player.setYaw(mc.player.getYaw() + yawDelta * yawFactor);
        mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + pitchDelta * pitchFactor, -90.0f, 90.0f));
    }

    private Vec3d getAimPoint(PlayerEntity target) {
        double y = switch (aimPart.getModeIndex()) {
            case 1, 2 -> target.getEyeY();
            case 3 -> target.getBoundingBox().getCenter().y;
            default -> target.getY() + target.getHeight() * 0.5;
        };
        return new Vec3d(target.getX(), y, target.getZ());
    }

    private boolean hasWeapon() {
        var stack = mc.player.getMainHandStack();
        return stack.isOf(Items.WOODEN_SWORD) || stack.isOf(Items.STONE_SWORD)
            || stack.isOf(Items.IRON_SWORD) || stack.isOf(Items.GOLDEN_SWORD)
            || stack.isOf(Items.DIAMOND_SWORD) || stack.isOf(Items.NETHERITE_SWORD)
            || stack.isOf(Items.WOODEN_AXE) || stack.isOf(Items.STONE_AXE)
            || stack.isOf(Items.IRON_AXE) || stack.isOf(Items.GOLDEN_AXE)
            || stack.isOf(Items.DIAMOND_AXE) || stack.isOf(Items.NETHERITE_AXE)
            || stack.isOf(Items.BOW) || stack.isOf(Items.CROSSBOW) || stack.isOf(Items.TRIDENT);
    }
}
