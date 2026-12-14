package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoReplenish extends Module {
    private final Setting refillAt = addAndReturn(Setting.number("RefillAt", 8, 1, 32, 1));
    private final Setting hotbarOnly = addAndReturn(Setting.bool("HotbarOnly", false));
    private final Setting refillThreshold = addAndReturn(Setting.number("RefillThreshold", 16, 1, 63, 1));
    private final Setting refillTotems = addAndReturn(Setting.bool("RefillTotems", true));
    private final Setting refillPearls = addAndReturn(Setting.bool("RefillPearls", true));
    private final Setting refillCrystals = addAndReturn(Setting.bool("RefillCrystals", true));
    private final Setting refillBlocks = addAndReturn(Setting.bool("RefillBlocks", true));
    private final Setting refillDelay = addAndReturn(Setting.number("RefillDelayTicks", 1, 0, 6, 1));

    private int delay;

    public AutoReplenish() {
        super("AutoReplenish", "Refills low hotbar stacks from inventory", Category.SURVIVAL);
        setVietnamese("Tự bù vật phẩm", "Tự bù stack vật phẩm trong hotbar từ túi đồ");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.interactionManager == null) return;
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        if (delay > 0) { delay--; return; }

        int sourceStart = hotbarOnly.isEnabled() ? 0 : 9;
        for (int hotbar = 0; hotbar < 9; hotbar++) {
            ItemStack target = mc.player.getInventory().getStack(hotbar);
            if (target.isEmpty() || !isAllowed(target.getItem())) continue;
            int threshold = Math.min(refillAt.getValue(), Math.max(1, refillThreshold.getValue()));
            if (target.getCount() >= threshold || target.getCount() >= target.getMaxCount()) continue;

            for (int source = sourceStart; source < 36; source++) {
                if (source == hotbar) continue;
                ItemStack candidate = mc.player.getInventory().getStack(source);
                if (candidate.isEmpty() || !ItemStack.areItemsAndComponentsEqual(target, candidate)) continue;
                int handlerSlot = source < 9 ? 36 + source : source;
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                    handlerSlot, hotbar, SlotActionType.SWAP, mc.player);
                delay = refillDelay.getValue();
                return;
            }
        }
    }

    private boolean isAllowed(Item item) {
        if (item == Items.TOTEM_OF_UNDYING) return refillTotems.isEnabled();
        if (item == Items.ENDER_PEARL) return refillPearls.isEnabled();
        if (item == Items.END_CRYSTAL) return refillCrystals.isEnabled();
        return refillBlocks.isEnabled() && item.getDefaultStack().isIn(net.minecraft.registry.tag.BlockTags.BASE_STONE_OVERWORLD)
            || refillBlocks.isEnabled() && item.getDefaultStack().getItem() instanceof net.minecraft.item.BlockItem;
    }
}
