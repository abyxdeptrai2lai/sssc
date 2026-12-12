package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class AntiAFK extends Module {
    public boolean rotateView = true;
    public boolean hopJump = false;
    public int intervalTicks = 80;

    private int tickCounter = 0;

    public AntiAFK() {
        super("AntiAFK", "Prevents idle kick with look/jump options", Category.MISC);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;

        tickCounter++;
        if (tickCounter < Math.max(20, intervalTicks)) return;
        tickCounter = 0;

        if (rotateView) {
            mc.player.setYaw(mc.player.getYaw() + 8.0f);
        }
        if (hopJump && mc.player.isOnGround()) {
            mc.player.jump();
        }
    }
}
