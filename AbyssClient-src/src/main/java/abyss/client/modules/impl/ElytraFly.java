package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class ElytraFly extends Module {
    public ElytraFly() {
        super("ElytraFly", "Starts fall flying and applies velocity", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (!mc.player.isFallFlying() && !mc.player.isOnGround()) {
            mc.player.startFallFlying();
        }
        if (mc.player.isFallFlying()) {
            net.minecraft.util.math.Vec3d look = mc.player.getRotationVector().multiply(0.8);
            mc.player.setVelocity(look.x, look.y, look.z);
        }
    }
}
