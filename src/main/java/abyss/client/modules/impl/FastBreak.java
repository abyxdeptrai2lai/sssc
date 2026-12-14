package abyss.client.modules.impl;
import abyss.client.Category; import abyss.client.module.Module; import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket; import net.minecraft.util.hit.BlockHitResult; import net.minecraft.util.hit.HitResult; import net.minecraft.util.math.BlockPos;
public class FastBreak extends Module {
    private BlockPos last = null;
    public FastBreak() { super("FastBreak", "FastBreak", Category.SURVIVAL); }
    @Override public void onTick() {
        if (!isEnabled()) return; var mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        if (mc.crosshairTarget instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) {
            if (!b.getBlockPos().equals(last)) { last = b.getBlockPos().toImmutable(); mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, last, b.getSide())); }
        } else last = null;
    }
}
