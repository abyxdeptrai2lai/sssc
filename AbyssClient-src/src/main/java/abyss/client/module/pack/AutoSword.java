package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.SwordItem;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class AutoSword extends Module {
    private final Setting returnSlot = addAndReturn(Setting.bool("ReturnSlot", true));
    private final Setting switchBackOnIdle = addAndReturn(Setting.bool("SwitchBackOnIdle", false));
    private final Setting playersOnly = addAndReturn(Setting.bool("PlayersOnly", true));

    private int previousSlot = -1;
    private int selectedByModule = -1;

    public AutoSword() {
        super("AutoSword", "Selects a sword while attacking a valid target", Category.PVP);
        setVietnamese("Tự chọn kiếm", "Tự chọn kiếm trong hotbar khi đang ngắm mục tiêu và tấn công");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.options == null || mc.world == null) return;
        boolean attackingTarget = mc.options.attackKey.isPressed()
            && mc.crosshairTarget != null
            && mc.crosshairTarget.getType() == HitResult.Type.ENTITY
            && mc.crosshairTarget instanceof EntityHitResult hit
            && hit.getEntity() instanceof LivingEntity living
            && living.isAlive()
            && (!playersOnly.isEnabled() || living instanceof PlayerEntity);

        if (!attackingTarget) {
            if (switchBackOnIdle.isEnabled() || returnSlot.isEnabled()) restoreSlot();
            return;
        }

        int best = findSword();
        if (best < 0 || best == mc.player.getInventory().selectedSlot) return;
        if (previousSlot < 0) previousSlot = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = best;
        selectedByModule = best;
    }

    private int findSword() {
        int best = -1;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof SwordItem) {
                best = i;
                break;
            }
        }
        return best;
    }

    private void restoreSlot() {
        if (previousSlot < 0 || mc == null || mc.player == null) return;
        if (mc.player.getInventory().selectedSlot == selectedByModule) {
            mc.player.getInventory().selectedSlot = previousSlot;
        }
        previousSlot = -1;
        selectedByModule = -1;
    }

    @Override
    protected void onDisable() {
        restoreSlot();
    }
}
