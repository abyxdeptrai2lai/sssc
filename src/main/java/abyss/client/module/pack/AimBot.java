package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Aim assistance: rotates toward the nearest living target inside the configured FOV/range. */
public final class AimBot extends Module {
    private final Setting range = addAndReturn(Setting.number("Range", 5, 1, 12, 1));
    private final Setting fov = addAndReturn(Setting.number("FOV", 90, 10, 180, 5));
    private final Setting smooth = addAndReturn(Setting.number("Smooth", 35, 5, 100, 5));
    private final Setting playersOnly = addAndReturn(Setting.bool("PlayersOnly", true));

    public AimBot() {
        super("AimBot", "Rotates toward a nearby living target", Category.PVP);
        setVietnamese("Hỗ trợ ngắm", "Hỗ trợ xoay góc nhìn về mục tiêu gần");
    }

    private Setting addAndReturn(Setting setting) { addSetting(setting); return setting; }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.currentScreen != null) return;
        Entity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || entity == mc.player || !living.isAlive()) continue;
            if (playersOnly.isEnabled() && !(entity instanceof net.minecraft.entity.player.PlayerEntity)) continue;
            double distance = mc.player.distanceTo(entity);
            if (distance > range.getValue() || distance >= bestDistance) continue;
            if (angleTo(entity) > fov.getValue() * 0.5) continue;
            best = entity;
            bestDistance = distance;
        }
        if (best == null) return;

        Vec3d delta = best.getBoundingBox().getCenter().subtract(mc.player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float targetYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float targetPitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        float factor = MathHelper.clamp(smooth.getValue() / 100.0f, 0.05f, 1.0f);
        mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(targetYaw - mc.player.getYaw()) * factor);
        mc.player.setPitch(mc.player.getPitch() + MathHelper.wrapDegrees(targetPitch - mc.player.getPitch()) * factor);
    }

    private double angleTo(Entity entity) {
        Vec3d delta = entity.getBoundingBox().getCenter().subtract(mc.player.getEyePos());
        float yaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z)));
        float dy = Math.abs(MathHelper.wrapDegrees(yaw - mc.player.getYaw()));
        float dp = Math.abs(MathHelper.wrapDegrees(pitch - mc.player.getPitch()));
        return Math.sqrt(dy * dy + dp * dp);
    }
}
