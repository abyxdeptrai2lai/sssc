package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.item.Items;

public class AutoShield extends Module {
    private final Setting healthTrigger = addAndReturn(Setting.number("HealthTrigger", 12, 2, 20, 1));
    private final Setting blockExplosions = addAndReturn(Setting.bool("BlockExplosions", true));
    private final Setting triggerRange = addAndReturn(Setting.number("TriggerRange", 4, 2, 8, 1));
    private final Setting blockArrows = addAndReturn(Setting.bool("BlockArrows", true));
    private final Setting blockMelee = addAndReturn(Setting.bool("BlockMelee", true));

    private boolean holdingUse;
    private boolean previousUsePressed;

    public AutoShield() {
        super("AutoShield", "Raises a held shield when a nearby threat is detected", Category.PVP);
        setVietnamese("Tự giơ khiên", "Tự dùng khiên đang cầm khi có mối đe dọa ở gần");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.options == null) return;

        boolean hasShield = mc.player.getOffHandStack().isOf(Items.SHIELD)
            || mc.player.getMainHandStack().isOf(Items.SHIELD);
        if (!hasShield) {
            releaseUseKey();
            return;
        }

        double range = triggerRange.getValue();
        boolean lowHealth = mc.player.getHealth() <= healthTrigger.getValue();
        boolean arrowThreat = false;
        boolean meleeThreat = false;
        boolean explosionThreat = false;

        for (Entity entity : mc.world.getOtherEntities(mc.player,
                mc.player.getBoundingBox().expand(range))) {
            if (!entity.isAlive() || mc.player.squaredDistanceTo(entity) > range * range) continue;

            if (blockArrows.isEnabled() && entity instanceof PersistentProjectileEntity projectile
                    && projectile.getOwner() != mc.player) {
                arrowThreat = true;
            }
            if (blockMelee.isEnabled() && entity instanceof HostileEntity) {
                meleeThreat = true;
            }
            if (blockExplosions.isEnabled() && entity instanceof TntEntity tnt && tnt.getFuse() <= 10) {
                explosionThreat = true;
            }
        }

        boolean shouldBlock = arrowThreat || explosionThreat || (lowHealth && meleeThreat);
        if (shouldBlock && !holdingUse) {
            previousUsePressed = mc.options.useKey.isPressed();
            holdingUse = true;
        }
        if (shouldBlock) mc.options.useKey.setPressed(true);
        else releaseUseKey();
    }

    private void releaseUseKey() {
        if (!holdingUse) return;
        if (mc != null && mc.options != null) mc.options.useKey.setPressed(previousUsePressed);
        holdingUse = false;
    }

    @Override
    protected void onDisable() {
        releaseUseKey();
    }
}
