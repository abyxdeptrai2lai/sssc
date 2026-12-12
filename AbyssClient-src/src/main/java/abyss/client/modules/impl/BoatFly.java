package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class BoatFly extends Module {
    public BoatFly() {
        super("BoatFly", "Controls boat velocity in air", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (mc.player.getVehicle() instanceof net.minecraft.entity.vehicle.BoatEntity boat) {
            double vy = mc.options.jumpKey.isPressed() ? 0.35 : (mc.options.sneakKey.isPressed() ? -0.25 : 0.0);
            boat.setVelocity(boat.getVelocity().x, vy, boat.getVelocity().z);
        }
    }
}
