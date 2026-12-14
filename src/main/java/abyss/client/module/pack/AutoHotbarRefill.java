package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoHotbarRefill extends Module {
    private final Setting refillCrystalsSetting = addAndReturn(Setting.bool("RefillCrystals", true));
    private final Setting refillAnchorsSetting = addAndReturn(Setting.bool("RefillAnchors", true));
    private final Setting refillGlowstoneSetting = addAndReturn(Setting.bool("RefillGlowstone", true));
    private final Setting minHotbarCountSetting = addAndReturn(Setting.number("MinHotbarCount", 1, 0, 16, 1));
    private final Setting refillDelayTicksSetting = addAndReturn(Setting.number("RefillDelayTicks", 1, 0, 8, 1));

    private int tickTimer = 0;

    public AutoHotbarRefill() {
        super("AutoHotbarRefill", "Automatically pulls End Crystals, Respawn Anchors, and Glowstone from inventory to hotbar when low or empty", Category.SURVIVAL);
        setVietnamese("Tự bù Crystal/Anchor/Glowstone", "Hết Crystal, Anchor hoặc Glowstone ở hotbar thì tự lấy từ túi đồ vào");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.interactionManager == null) return;
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;

        if (tickTimer > 0) {
            tickTimer--;
            return;
        }

        int threshold = minHotbarCountSetting.getValue();

        if (refillCrystalsSetting.isEnabled() && tryRefillItem(Items.END_CRYSTAL, threshold)) {
            tickTimer = refillDelayTicksSetting.getValue();
            return;
        }
        if (refillAnchorsSetting.isEnabled() && tryRefillItem(Items.RESPAWN_ANCHOR, threshold)) {
            tickTimer = refillDelayTicksSetting.getValue();
            return;
        }
        if (refillGlowstoneSetting.isEnabled() && tryRefillItem(Items.GLOWSTONE, threshold)) {
            tickTimer = refillDelayTicksSetting.getValue();
        }
    }

    private boolean tryRefillItem(Item item, int threshold) {
        if (mc == null || mc.player == null || mc.interactionManager == null) return false;

        int hotbarCount = 0;
        int targetHotbarSlot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.isOf(item)) {
                hotbarCount += st.getCount();
                if (targetHotbarSlot == -1 && st.getCount() < st.getMaxCount()) {
                    targetHotbarSlot = i;
                }
            }
        }

        if (hotbarCount > threshold) return false;

        if (targetHotbarSlot == -1) {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).isEmpty()) {
                    targetHotbarSlot = i;
                    break;
                }
            }
        }
        if (targetHotbarSlot == -1) {
            targetHotbarSlot = 8;
        }

        int invSlot = -1;
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) {
                invSlot = i;
                break;
            }
        }
        if (invSlot == -1) return false;

        int syncId = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(syncId, invSlot, targetHotbarSlot, SlotActionType.SWAP, mc.player);
        return true;
    }
}
