package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class AutoEXP extends Module {
    private final Setting repairBelow = addAndReturn(Setting.number("RepairBelow", 80, 10, 100, 10));
    private final Setting restoreSlot = addAndReturn(Setting.bool("RestoreSlot", true));
    private final Setting minDurabilityPct = addAndReturn(Setting.number("MinDurabilityPct", 75, 10, 99, 5));
    private final Setting throwDelay = addAndReturn(Setting.number("ThrowDelayTicks", 1, 0, 5, 1));
    private final Setting lookDownFeet = addAndReturn(Setting.bool("LookDownFeet", true));
    private final Setting stopWhenFull = addAndReturn(Setting.bool("StopWhenFull", true));
    private final Setting autoSwitchBack = addAndReturn(Setting.bool("AutoSwitchBack", true));

    private int waitTicks;
    private int previousSlot = -1;
    private float previousPitch;
    private int swappedInventorySlot = -1;
    private int swappedHotbarSlot = -1;

    public AutoEXP() {
        super("AutoEXP", "Uses experience bottles to repair damaged Mending gear", Category.SURVIVAL);
        setVietnamese("Tự ném EXP", "Chỉ tự dùng bình EXP khi đồ có Mending bị giảm độ bền");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;

        if (waitTicks > 0) {
            waitTicks--;
            if (waitTicks == 0) restoreViewAndSlot();
            return;
        }

        if (!hasDamagedMendingGear()) return;
        int bottleSlot = findBottleSlot();
        if (bottleSlot < 0) return;

        previousSlot = mc.player.getInventory().selectedSlot;
        if (bottleSlot >= 9) {
            int hotbarSlot = previousSlot;
            swappedInventorySlot = bottleSlot;
            swappedHotbarSlot = hotbarSlot;
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                bottleSlot, hotbarSlot, SlotActionType.SWAP, mc.player);
            bottleSlot = hotbarSlot;
        }

        previousPitch = mc.player.getPitch();
        mc.player.getInventory().selectedSlot = bottleSlot;
        if (lookDownFeet.isEnabled()) mc.player.setPitch(90.0f);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.swingHand(Hand.MAIN_HAND);
        waitTicks = Math.max(1, throwDelay.getValue());
    }

    private boolean hasDamagedMendingGear() {
        if (mc == null || mc.player == null || mc.world == null) return false;
        int threshold = Math.min(repairBelow.getValue(), minDurabilityPct.getValue());
        var mending = mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT)
            .getEntry(Enchantments.MENDING).orElse(null);
        if (mending == null) return false;

        if (isRepairableMendingItem(mc.player.getMainHandStack(), mending, threshold)) return true;
        if (isRepairableMendingItem(mc.player.getOffHandStack(), mending, threshold)) return true;
        for (ItemStack armor : mc.player.getArmorItems()) {
            if (isRepairableMendingItem(armor, mending, threshold)) return true;
        }
        return false;
    }

    private boolean isRepairableMendingItem(ItemStack stack,
            net.minecraft.registry.entry.RegistryEntry<net.minecraft.enchantment.Enchantment> mending,
            int threshold) {
        if (stack == null || stack.isEmpty() || !stack.isDamageable() || !stack.isDamaged()) return false;
        if (EnchantmentHelper.getLevel(mending, stack) <= 0) return false;
        int remaining = (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage();
        return !stopWhenFull.isEnabled() || remaining < threshold;
    }

    private int findBottleSlot() {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.EXPERIENCE_BOTTLE)) return i;
        }
        return -1;
    }

    private void restoreViewAndSlot() {
        if (mc == null || mc.player == null) return;

        if (swappedInventorySlot >= 9 && swappedInventorySlot < 36
                && swappedHotbarSlot >= 0 && swappedHotbarSlot < 9
                && mc.interactionManager != null
                && mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                swappedInventorySlot, swappedHotbarSlot, SlotActionType.SWAP, mc.player);
        }
        swappedInventorySlot = -1;
        swappedHotbarSlot = -1;

        if (lookDownFeet.isEnabled() && previousSlot >= 0) mc.player.setPitch(previousPitch);
        if (restoreSlot.isEnabled() && autoSwitchBack.isEnabled()
                && previousSlot >= 0 && previousSlot < 9) {
            mc.player.getInventory().selectedSlot = previousSlot;
        }
        previousSlot = -1;
    }

    @Override
    protected void onDisable() {
        waitTicks = 0;
        restoreViewAndSlot();
    }
}
