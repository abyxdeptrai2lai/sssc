package abyss.client.modules.impl;
import abyss.client.Category; import abyss.client.module.Module; import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem; import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket; import net.minecraft.util.Hand; import net.minecraft.util.hit.BlockHitResult; import net.minecraft.util.hit.HitResult; import net.minecraft.util.math.BlockPos; import net.minecraft.util.math.Direction; import net.minecraft.util.math.Vec3d; import net.minecraft.world.RaycastContext;
public class Scaffold extends Module {
    public Scaffold() { super("Scaffold", "Scaffold", Category.MISC); }
    @Override public void onTick() {
        if (!isEnabled()) return; var mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        var mb = mc.player.getMainHandStack().getItem() instanceof BlockItem;
        var ob = mc.player.getOffHandStack().getItem() instanceof BlockItem;
        if (!mb && !ob) return; var h = mb ? Hand.MAIN_HAND : Hand.OFF_HAND;
        var s = mc.player.getEntityPos(); var e = s.subtract(0, 1.35, 0);
        var hit = mc.world.raycast(new RaycastContext(s, e, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player));
        if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
            var tp = hit.getBlockPos().offset(hit.getSide());
            if (mc.world.getBlockState(tp).isAir() && mc.interactionManager.interactBlock(mc.player, h, new BlockHitResult(Vec3d.ofCenter(hit.getBlockPos()), Direction.UP, hit.getBlockPos(), false)).isAccepted()) {
                mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(h));
                mc.player.swingHand(h);
            }
        }
    }
}
