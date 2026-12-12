package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class AirPlace extends Module {
    public AirPlace() {
        super("AirPlace", "Places block below player", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.interactionManager != null && mc.options.useKey.isPressed()) {
            net.minecraft.util.math.BlockPos b = mc.player.getBlockPos().down();
            net.minecraft.util.hit.BlockHitResult hr = new net.minecraft.util.hit.BlockHitResult(net.minecraft.util.math.Vec3d.ofCenter(b), net.minecraft.util.math.Direction.UP, b, false);
            mc.interactionManager.interactBlock(mc.player, net.minecraft.util.Hand.MAIN_HAND, hr);
        }
    }
}
