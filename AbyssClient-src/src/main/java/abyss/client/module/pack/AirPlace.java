package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AirPlace extends Module {
    private final Setting airPlaceRangeSetting = addAndReturn(Setting.number("AirPlaceRange", 5, 2, 7, 1));
    private final Setting showBlockPreviewSetting = addAndReturn(Setting.bool("ShowBlockPreview", true));
    private final Setting swingHandSetting = addAndReturn(Setting.bool("SwingHand", true));

    private int placeCooldown = 0;

    public AirPlace() {
        super("AirPlace", "Places blocks mid-air without needing a neighboring block", Category.SURVIVAL);
        setVietnamese("Đặt block giữa không", "Đặt block lơ lửng giữa không trung không cần block tựa");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null || mc.options == null) return;
        if (placeCooldown > 0) {
            placeCooldown--;
            return;
        }
        if (!mc.options.useKey.isPressed()) return;

        ItemStack held = mc.player.getMainHandStack();
        if (held.isEmpty() || !(held.getItem() instanceof BlockItem)) return;

        double dist = Math.min(6.0, Math.max(2.0, airPlaceRangeSetting.getValue()));
        Vec3d eye = mc.player.getEyePos();
        Vec3d look = mc.player.getRotationVec(1.0f);
        Vec3d aimPos = eye.add(look.multiply(dist));
        BlockPos targetPos = BlockPos.ofFloored(aimPos);

        BlockState state = mc.world.getBlockState(targetPos);
        if (!state.isReplaceable()) return;

        // Tranh dat de len nguoi choi
        if (mc.player.getBoundingBox().intersects(targetPos.getX(), targetPos.getY(), targetPos.getZ(),
                targetPos.getX() + 1.0, targetPos.getY() + 1.0, targetPos.getZ() + 1.0)) {
            return;
        }

        Direction side = Direction.getFacing(look.x, look.y, look.z).getOpposite();
        Vec3d hitVec = Vec3d.ofCenter(targetPos);
        BlockHitResult bhr = new BlockHitResult(hitVec, side, targetPos, false);

        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, bhr);
        if (swingHandSetting.isEnabled()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
        placeCooldown = 2;
    }
}
