package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public class Scaffold extends Module {
    private static final Direction[] DIRS = new Direction[]{
        Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN
    };

    public boolean onlyHeldBlock = true;

    public Scaffold() {
        super("Scaffold", "Fast block placement using held block only", Category.MISC);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return;
        if (mc.interactionManager.getCurrentGameMode() == GameMode.SPECTATOR) return;

        Hand hand = getHeldBlockHand(mc.player.getMainHandStack(), mc.player.getOffHandStack());
        if (hand == null) return;

        BlockPos below = mc.player.getBlockPos().down();
        if (!isEmptyOrReplaceable(mc, below)) return;

        BlockPos underBelow = below.down();
        if (hasSolidSupport(mc, underBelow)) {
            if (placeAgainst(mc, hand, underBelow, Direction.UP)) return;
        }

        for (Direction dir : DIRS) {
            BlockPos support = below.offset(dir);
            if (hasSolidSupport(mc, support)) {
                if (placeAgainst(mc, hand, support, dir.getOpposite())) return;
            }
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos side = below.add(dx, 0, dz);
                if (!isEmptyOrReplaceable(mc, side)) continue;
                for (Direction dir : DIRS) {
                    BlockPos support = side.offset(dir);
                    if (hasSolidSupport(mc, support)) {
                        if (placeAgainst(mc, hand, support, dir.getOpposite())) return;
                    }
                }
            }
        }
    }

    private boolean placeAgainst(MinecraftClient mc, Hand hand, BlockPos supportPos, Direction face) {
        Vec3d hitPos = new Vec3d(
            supportPos.getX() + 0.5 + face.getOffsetX() * 0.5,
            supportPos.getY() + 0.5 + face.getOffsetY() * 0.5,
            supportPos.getZ() + 0.5 + face.getOffsetZ() * 0.5
        );
        BlockHitResult hit = new BlockHitResult(hitPos, face, supportPos, false);
        ActionResult res = mc.interactionManager.interactBlock(mc.player, hand, hit);
        if (res.isAccepted()) {
            mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(hand));
            mc.player.swingHand(hand);
            return true;
        }
        return false;
    }

    private Hand getHeldBlockHand(ItemStack main, ItemStack off) {
        if (isBlockStack(main)) return Hand.MAIN_HAND;
        if (isBlockStack(off)) return Hand.OFF_HAND;
        return null;
    }

    private boolean isBlockStack(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof BlockItem;
    }

    private boolean hasSolidSupport(MinecraftClient mc, BlockPos pos) {
        BlockState state = mc.world.getBlockState(pos);
        return state != null && !state.isAir() && !state.isReplaceable() && state.getFluidState().isEmpty();
    }

    private boolean isEmptyOrReplaceable(MinecraftClient mc, BlockPos pos) {
        BlockState state = mc.world.getBlockState(pos);
        return state == null || state.isAir() || state.isReplaceable();
    }
}
