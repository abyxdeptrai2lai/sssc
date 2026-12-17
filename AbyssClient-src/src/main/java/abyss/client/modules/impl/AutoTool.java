package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class AutoTool extends Module {
    public AutoTool() {
        super("AutoTool", "Selects best tool from PlayerInventory", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult bhr) {
            net.minecraft.block.BlockState targetState = mc.world.getBlockState(bhr.getBlockPos());
            int bestSlot = -1;
            float bestSpeed = 1.0f;
            for (int i = 0; i < 9; i++) {
                float sp = mc.player.getInventory().getStack(i).getMiningSpeedMultiplier(targetState);
                if (sp > bestSpeed) {
                    bestSpeed = sp;
                    bestSlot = i;
                }
            }
            if (bestSlot != -1) mc.player.getInventory().setSelectedSlot(bestSlot);
        }
    }
}
