package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class Jesus extends Module {
    public Jesus() {
        super("Jesus", "Walks over water below player", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        net.minecraft.util.math.BlockPos below = mc.player.getBlockPos().down();
        if (mc.world.getBlockState(below).getFluidState().isIn(net.minecraft.registry.tag.FluidTags.WATER)) {
            mc.player.setPosition(mc.player.getX(), below.getY() + 1.0, mc.player.getZ());
        }
    }
}
