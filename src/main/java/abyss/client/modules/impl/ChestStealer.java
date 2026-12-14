package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class ChestStealer extends Module {
    public ChestStealer() {
        super("ChestStealer", "Clicks slots in GenericContainerScreen", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.interactionManager != null && mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.GenericContainerScreen container) {
            int rows = container.getScreenHandler().getRows();
            for (int slot = 0; slot < rows * 9; slot++) {
                if (!container.getScreenHandler().getSlot(slot).getStack().isEmpty()) {
                    mc.interactionManager.clickSlot(container.getScreenHandler().syncId, slot, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, mc.player);
                }
            }
        }
    }
}
