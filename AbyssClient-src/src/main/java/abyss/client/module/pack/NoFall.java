package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class NoFall extends Module {
    public float minFallDistance = 2.5f;
    public boolean spoofOnGround = true;

    public NoFall() {
        super("NoFall", "Prevents fall damage with configurable fall threshold", Category.SURVIVAL);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null || mc.getNetworkHandler() == null) return;
        if (mc.player.isFallFlying() || mc.player.getAbilities().creativeMode) return;

        if (mc.player.fallDistance >= minFallDistance) {
            if (spoofOnGround) {
                mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true));
            }
            mc.player.setOnGround(true);
            mc.player.fallDistance = 0.0f;
        }
    }
}
