package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class ChestStealer extends Module {
    private final Setting lootDelay = addAndReturn(Setting.number("LootDelay", 2, 0, 15, 1));
    private final Setting autoClose = addAndReturn(Setting.bool("AutoClose", true));
    private final Setting autoCloseEmpty = addAndReturn(Setting.bool("AutoCloseEmpty", true));
    private final Setting skipTrash = addAndReturn(Setting.bool("SkipTrashItems", false));

    private int waitTicks;

    public ChestStealer() {
        super("ChestStealer", "Moves eligible items from an open container into inventory", Category.SURVIVAL);
        setVietnamese("Lấy đồ rương nhanh", "Tự chuyển vật phẩm phù hợp từ rương đang mở vào túi");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.interactionManager == null) return;
        if (waitTicks > 0) { waitTicks--; return; }
        if (!(mc.currentScreen instanceof GenericContainerScreen container)) return;

        GenericContainerScreenHandler handler = container.getScreenHandler();
        int totalSlots = handler.getRows() * 9;
        boolean hasEligibleItems = false;

        for (int i = 0; i < totalSlots; i++) {
            ItemStack stack = handler.getSlot(i).getStack();
            if (stack.isEmpty() || (skipTrash.isEnabled() && isTrash(stack))) continue;
            hasEligibleItems = true;
            mc.interactionManager.clickSlot(handler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
            waitTicks = lootDelay.getValue();
            return;
        }

        if (!hasEligibleItems && autoClose.isEnabled() && autoCloseEmpty.isEnabled()) {
            mc.player.closeHandledScreen();
        }
    }

    private boolean isTrash(ItemStack stack) {
        return stack.isOf(Items.ROTTEN_FLESH) || stack.isOf(Items.POISONOUS_POTATO)
            || stack.isOf(Items.SPIDER_EYE) || stack.isOf(Items.FERMENTED_SPIDER_EYE)
            || stack.isOf(Items.DEAD_BUSH);
    }

    @Override
    protected void onDisable() {
        waitTicks = 0;
    }
}
