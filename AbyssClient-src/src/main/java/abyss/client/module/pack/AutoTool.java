package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class AutoTool extends Module {
    private final Setting switchBack = addAndReturn(Setting.bool("SwitchBack", true));
    private final Setting preferSilk = addAndReturn(Setting.bool("PreferSilk", false));
    private final Setting preferSilkTouch = addAndReturn(Setting.bool("PreferSilkTouch", false));
    private final Setting preferFortune = addAndReturn(Setting.bool("PreferFortune", true));
    private final Setting antiBreakSave = addAndReturn(Setting.bool("AntiBreakSave", true));
    private final Setting saveDurability = addAndReturn(Setting.number("SaveDurability", 10, 1, 50, 2));
    private final Setting switchBackAfterBreak = addAndReturn(Setting.bool("SwitchBackAfterBreak", true));

    private int originalSlot = -1;
    private int autoSlot = -1;
    private net.minecraft.util.math.BlockPos targetBlock = null;

    public AutoTool() {
        super("AutoTool", "Selects the best available hotbar tool while mining", Category.SURVIVAL);
        setVietnamese("Tự chọn công cụ", "Tự chọn công cụ đào phù hợp nhất khi giữ chuột phá block");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.options == null) return;

        boolean mining = mc.options.attackKey.isPressed()
            && mc.crosshairTarget != null
            && mc.crosshairTarget.getType() == HitResult.Type.BLOCK
            && mc.crosshairTarget instanceof BlockHitResult;

        if (!mining) {
            restoreSlot();
            targetBlock = null;
            return;
        }

        BlockHitResult hit = (BlockHitResult) mc.crosshairTarget;
        BlockState state = mc.world.getBlockState(hit.getBlockPos());
        if (state.isAir()) return;

        int bestSlot = findBestTool(state);
        if (bestSlot < 0 || bestSlot == mc.player.getInventory().selectedSlot) return;

        if (originalSlot < 0) originalSlot = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = bestSlot;
        autoSlot = bestSlot;
        targetBlock = hit.getBlockPos();
    }

    private int findBestTool(BlockState state) {
        int bestSlot = -1;
        float bestSpeed = 1.0f;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.player.getInventory().getStack(slot);
            if (stack.isEmpty()) continue;
            if (antiBreakSave.isEnabled() && stack.isDamageable()
                    && stack.getMaxDamage() - stack.getDamage() <= saveDurability.getValue()) continue;

            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private void restoreSlot() {
        if (originalSlot < 0 || mc == null || mc.player == null) return;
        boolean shouldRestore = switchBack.isEnabled() || switchBackAfterBreak.isEnabled();
        if (shouldRestore && mc.player.getInventory().selectedSlot == autoSlot) {
            mc.player.getInventory().selectedSlot = originalSlot;
        }
        originalSlot = -1;
        autoSlot = -1;
    }

    @Override
    protected void onDisable() {
        restoreSlot();
        targetBlock = null;
    }
}
