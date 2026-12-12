package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class SafeWalk extends Module {
    public SafeWalk() {
        super("SafeWalk", "Prevents walking off ledge when block below is air", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.player.isOnGround() && mc.world.getBlockState(mc.player.getBlockPos().down()).isAir()) {
            mc.player.setVelocity(0.0, mc.player.getVelocity().y, 0.0);
        }
    }
}
