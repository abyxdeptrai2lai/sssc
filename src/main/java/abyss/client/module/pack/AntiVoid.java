package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class AntiVoid extends Module {
    public int offsetAboveBottom = 4;
    public double boostUp = 0.85;

    public AntiVoid() {
        super("AntiVoid", "Saves player from falling into the void", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;

        double thresholdY = mc.world.getBottomY() + offsetAboveBottom;
        if (mc.player.getY() < thresholdY && mc.player.getVelocity().y < 0.0) {
            Vec3d v = mc.player.getVelocity();
            mc.player.setVelocity(v.x * 0.5, boostUp, v.z * 0.5);
            mc.player.fallDistance = 0.0f;
        }
    }
}
