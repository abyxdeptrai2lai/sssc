package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class AutoHotbarRefill extends Module {
    public AutoHotbarRefill() {
        super("AutoHotbarRefill", "Refills hotbar items from PlayerInventory", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.interactionManager != null) {
            net.minecraft.item.ItemStack held = mc.player.getMainHandStack();
            if (!held.isEmpty() && held.getCount() < held.getMaxCount()) {
                for (int i = 9; i < 36; i++) {
                    if (net.minecraft.item.ItemStack.areItemsAndComponentsEqual(held, mc.player.getInventory().getStack(i))) {
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, mc.player);
                        break;
                    }
                }
            }
        }
    }
}
