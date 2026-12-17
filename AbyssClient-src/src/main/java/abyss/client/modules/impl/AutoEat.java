package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;

public class AutoEat extends Module {
    public AutoEat() { super("AutoEat", "Automatically eats food", Category.SURVIVAL); }
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.interactionManager == null) return;
        if (mc.player.getHungerManager().isNotFull()) {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).contains(DataComponentTypes.FOOD)) {
                    mc.player.getInventory().setSelectedSlot(i);
                    mc.interactionManager.interactItem(mc.player, net.minecraft.util.Hand.MAIN_HAND);
                    break;
                }
            }
        }
    }
}
