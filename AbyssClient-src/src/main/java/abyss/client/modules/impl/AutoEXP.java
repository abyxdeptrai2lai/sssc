package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class AutoEXP extends Module {
    public AutoEXP() {
        super("AutoEXP", "Throws experience bottle via interactItem", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.interactionManager != null && mc.options.useKey.isPressed()) {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).isOf(net.minecraft.item.Items.EXPERIENCE_BOTTLE)) {
                    mc.player.getInventory().setSelectedSlot(i);
                    mc.interactionManager.interactItem(mc.player, net.minecraft.util.Hand.MAIN_HAND);
                    break;
                }
            }
        }
    }
}
