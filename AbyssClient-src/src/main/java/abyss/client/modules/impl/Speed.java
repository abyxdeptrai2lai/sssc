package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;
import abyss.client.mixin.InputAccessor;
import net.minecraft.util.math.Vec2f;

public class Speed extends Module {
    public Speed() {
        super("Speed", "Adjusts horizontal movement speed", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.player.input != null) {
            InputAccessor input = (InputAccessor) mc.player.input;
            Vec2f movement = input.abyss$getMovementVector();
            if (movement != null) {
                input.abyss$setMovementVector(new Vec2f(movement.x * 1.2f, movement.y * 1.2f));
            }
        }
    }
}
