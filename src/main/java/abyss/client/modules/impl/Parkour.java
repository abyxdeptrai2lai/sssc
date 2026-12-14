package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class Parkour extends Module {
    public Parkour() {
        super("Parkour", "Jumps near block edge", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.player.isOnGround() && mc.world.getBlockState(mc.player.getBlockPos().down()).isAir()) {
            mc.options.jumpKey.setPressed(true);
        }
    }
}
