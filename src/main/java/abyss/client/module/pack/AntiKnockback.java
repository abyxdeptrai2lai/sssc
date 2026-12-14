package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class AntiKnockback extends Module {
    public boolean cancelHorizontal = true;
    public boolean cancelVertical = false;

    private double lastVy = 0.0;

    public AntiKnockback() {
        super("AntiKnockback", "Reduces knockback with horizontal/vertical options", Category.PVP);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;

        Vec3d vel = mc.player.getVelocity();
        if (mc.player.hurtTime > 0) {
            double nx = cancelHorizontal ? 0.0 : vel.x;
            double nz = cancelHorizontal ? 0.0 : vel.z;
            double ny = cancelVertical ? Math.min(vel.y, lastVy) : vel.y;
            mc.player.setVelocity(nx, ny, nz);
            mc.player.velocityModified = false;
        }
        lastVy = mc.player.getVelocity().y;
    }
}
