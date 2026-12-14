package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class AutoLog extends Module {
    public AutoLog() {
        super("AutoLog", "Disconnects when health is low", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.player.getHealth() <= 6.0f && mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().getConnection().disconnect(net.minecraft.text.Text.literal("AutoLog"));
        }
    }
}
