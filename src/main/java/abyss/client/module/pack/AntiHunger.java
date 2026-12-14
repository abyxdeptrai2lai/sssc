package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class AntiHunger extends Module {
    public boolean preventSprintHunger = true;

    public AntiHunger() {
        super("AntiHunger", "Reduces hunger drain while moving", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null) return;

        if (preventSprintHunger && mc.player.isSprinting() && mc.player.getHungerManager().getFoodLevel() > 6) {
            mc.player.setSprinting(false);
        }
    }
}
