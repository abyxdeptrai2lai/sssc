package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class AutoMine extends Module {
    public AutoMine() {
        super("AutoMine", "Sends START_DESTROY_BLOCK on target block", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.getNetworkHandler() != null && mc.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult bhr && bhr.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
            mc.getNetworkHandler().sendPacket(new net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, bhr.getBlockPos(), bhr.getSide()));
        }
    }
}
