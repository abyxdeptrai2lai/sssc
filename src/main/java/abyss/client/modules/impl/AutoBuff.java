package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class AutoBuff extends Module {
    public AutoBuff() {
        super("AutoBuff", "Uses potion from inventory via interactItem", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.interactionManager != null) {
            for (int i = 0; i < mc.player.getInventory().main.size(); i++) {
                if (mc.player.getInventory().main.get(i).isOf(net.minecraft.item.Items.SPLASH_POTION)) {
                    mc.interactionManager.interactItem(mc.player, net.minecraft.util.Hand.MAIN_HAND);
                    break;
                }
            }
        }
    }
}
