package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
    private static final int OFFHAND_SLOT = 45;

    public boolean swapAnyOffhandItem = true;

    private int cachedTotemSlot = -1;
    private int pendingReturnSlot = -1;

    public AutoTotem() {
        super("AutoTotem", "Always swaps offhand to Totem of Undying immediately", Category.PVP);
        setEnabled(true);
    }

    @Override
    public void onDisable() {
        cachedTotemSlot = -1;
        pendingReturnSlot = -1;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return;

        int syncId = mc.player.playerScreenHandler.syncId;
        ItemStack cursor = mc.player.playerScreenHandler.getCursorStack();

        if (cursor != null && !cursor.isEmpty() && pendingReturnSlot != -1) {
            mc.interactionManager.clickSlot(syncId, pendingReturnSlot, 0, SlotActionType.PICKUP, mc.player);
            pendingReturnSlot = -1;
            return;
        }

        ItemStack offhand = mc.player.getOffHandStack();
        boolean hasOffhandItem = offhand != null && !offhand.isEmpty();
        if (offhand != null && offhand.isOf(Items.TOTEM_OF_UNDYING)) {
            pendingReturnSlot = -1;
            return;
        }
        if (!swapAnyOffhandItem && hasOffhandItem) {
            return;
        }

        int sourceSlot = findTotemSlotFast(mc);
        if (sourceSlot == -1) return;

        mc.interactionManager.clickSlot(syncId, sourceSlot, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(syncId, OFFHAND_SLOT, 0, SlotActionType.PICKUP, mc.player);

        ItemStack afterCursor = mc.player.playerScreenHandler.getCursorStack();
        if (afterCursor != null && !afterCursor.isEmpty()) {
            pendingReturnSlot = sourceSlot;
        }
        cachedTotemSlot = -1;
    }

    private int findTotemSlotFast(MinecraftClient mc) {
        if (cachedTotemSlot >= 0 && cachedTotemSlot < 36) {
            ItemStack cachedStack = mc.player.getInventory().getStack(cachedTotemSlot);
            if (cachedStack != null && cachedStack.isOf(Items.TOTEM_OF_UNDYING)) {
                return toContainerSlot(cachedTotemSlot);
            }
            cachedTotemSlot = -1;
        }

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack != null && stack.isOf(Items.TOTEM_OF_UNDYING)) {
                cachedTotemSlot = i;
                return 36 + i;
            }
        }

        for (int i = 9; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack != null && stack.isOf(Items.TOTEM_OF_UNDYING)) {
                cachedTotemSlot = i;
                return i;
            }
        }

        return -1;
    }

    private int toContainerSlot(int invIndex) {
        return invIndex < 9 ? (36 + invIndex) : invIndex;
    }
}
