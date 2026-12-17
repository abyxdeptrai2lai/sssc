package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class ScaffoldV2 extends Module {
    private final Setting delay = addAndReturn(Setting.number("PlaceDelay", 1, 1, 10, 1));
    private final Setting rotate = addAndReturn(Setting.bool("Rotate", true));
    private final Setting autoSwitch = addAndReturn(Setting.bool("AutoSwitch", true));
    private int ticks;

    public ScaffoldV2() {
        super("Scaffold V2", "Places a held block beneath the player while moving", Category.MISC);
        setVietnamese("Scaffold V2", "Tự đặt khối bên dưới khi di chuyển");
    }

    private Setting addAndReturn(Setting setting) { addSetting(setting); return setting; }

    @Override
    protected void onEnable() { ticks = 0; }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (++ticks < delay.getValue()) return;
        ticks = 0;
        if (mc.player.isSneaking() || !isMoving()) return;

        BlockPos target = BlockPos.ofFloored(mc.player.getX(), mc.player.getY() - 1.0, mc.player.getZ());
        if (!mc.world.getBlockState(target).isReplaceable()) return;

        if (!(mc.player.getMainHandStack().getItem() instanceof BlockItem)) {
            if (!autoSwitch.isEnabled()) return;
            int slot = findBlockSlot();
            if (slot < 0) return;
            mc.player.getInventory().setSelectedSlot(slot);
        }

        for (Direction direction : Direction.values()) {
            BlockPos neighbor = target.offset(direction);
            var state = mc.world.getBlockState(neighbor);
            if (state.isReplaceable() || !state.isSolidBlock(mc.world, neighbor)) continue;

            Direction face = direction.getOpposite();
            Vec3d hitPos = Vec3d.ofCenter(neighbor).add(
                    face.getOffsetX() * 0.5, face.getOffsetY() * 0.5, face.getOffsetZ() * 0.5);
            if (mc.player.getEyePos().squaredDistanceTo(hitPos) > 25.0) continue;

            if (rotate.isEnabled()) {
                Vec3d delta = hitPos.subtract(mc.player.getEyePos());
                double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
                mc.player.setYaw((float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0));
                mc.player.setPitch((float) -Math.toDegrees(Math.atan2(delta.y, horizontal)));
            }

            BlockHitResult hit = new BlockHitResult(hitPos, face, neighbor, false);
            var result = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            if (result.isAccepted()) mc.player.swingHand(Hand.MAIN_HAND);
            return;
        }
    }

    private boolean isMoving() {
        return mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
                || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed();
    }

    private int findBlockSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof BlockItem) return i;
        }
        return -1;
    }
}
