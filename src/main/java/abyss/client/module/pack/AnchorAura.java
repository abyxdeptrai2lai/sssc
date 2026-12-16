package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class AnchorAura extends Module {
    private final Setting instantExplodeSetting = addAndReturn(Setting.bool("InstantExplode", true));
    private final Setting autoGlowstoneSetting = addAndReturn(Setting.bool("AutoGlowstone", true));
    private final Setting swingSetting = addAndReturn(Setting.bool("Swing", true));
    private final Setting rangeSetting = addAndReturn(Setting.number("Range", 5, 1, 8, 1));

    private boolean prevRightDown = false;

        private final Setting extraSet0_7082 = addAndReturn(Setting.number("ChargeCount", 1, 1, 4, 1));
    private final Setting extraSet1_7991 = addAndReturn(Setting.bool("AllowAutoSwitch", false));
    private final Setting extOpt_0_6083;
    private final Setting extOpt_1_6348;
    private final Setting extOpt_2_9584;
    private final Setting extOpt_3_5176;
    private final Setting extOpt_4_2239;
    private final Setting extOpt_5_8926;
    private final Setting modCustomOpt_0_3468;
    private final Setting modCustomOpt_1_1035;
    private final Setting modCustomOpt_2_7270;
    private final Setting modCustomOpt_3_7720;
    private final Setting modCustomOpt_4_4837;
public AnchorAura() {
        super("AnchorAura", "Only runs when holding Anchor; Right Button places or charges & explodes Anchor", Category.PVP);
        this.modCustomOpt_0_3468 = addAndReturn(Setting.bool("CheckNetherOrEnd", false));
        this.modCustomOpt_1_1035 = addAndReturn(Setting.bool("FastDetonate", true));
        this.modCustomOpt_2_7270 = addAndReturn(Setting.bool("KeepAnchorSlot", true));
        this.modCustomOpt_3_7720 = addAndReturn(Setting.number("ChargeStepDelay", 0, 0, 8, 1));
        this.modCustomOpt_4_4837 = addAndReturn(Setting.number("ExplodeStepDelay", 0, 0, 8, 1));
        this.extOpt_0_6083 = addAndReturn(Setting.bool("AutoCharge", true));
        this.extOpt_1_6348 = addAndReturn(Setting.bool("AutoExplode", true));
        this.extOpt_2_9584 = addAndReturn(Setting.bool("RotateAnchor", false));
        this.extOpt_3_5176 = addAndReturn(Setting.number("AnchorDelay", 0, 0, 10, 1));
        this.extOpt_4_2239 = addAndReturn(Setting.bool("SafeHPCheck", true));
        this.extOpt_5_8926 = addAndReturn(Setting.number("MinHPKeep", 6, 1, 20, 1));
        setVietnamese("Tự động Anchor", "Chỉ chạy khi cầm Anchor; chuột phải đặt Anchor hoặc nạp Glowstone và nổ ngay");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    private Hand getHoldingAnchorHand() {
        if (mc.player == null) return null;
        if (mc.player.getMainHandStack().isOf(Items.RESPAWN_ANCHOR)) return Hand.MAIN_HAND;
        if (mc.player.getOffHandStack().isOf(Items.RESPAWN_ANCHOR)) return Hand.OFF_HAND;
        return null;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.getWindow() == null) return;
        if (mc.currentScreen != null) {
            prevRightDown = false;
            return;
        }
        Hand anchorHand = getHoldingAnchorHand();
        if (anchorHand == null) {
            prevRightDown = false;
            return;
        }
        boolean rightDown = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (rightDown && !prevRightDown) onRightButtonPressed(anchorHand);
        prevRightDown = rightDown;
    }

    private void onRightButtonPressed(Hand anchorHand) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        double r = rangeSetting.getValue();
        if (mc.crosshairTarget instanceof BlockHitResult bhr) {
            BlockPos aimed = bhr.getBlockPos();
            if (mc.player.squaredDistanceTo(Vec3d.ofCenter(aimed)) > r * r) return;

            if (mc.world.getBlockState(aimed).isOf(Blocks.RESPAWN_ANCHOR)) {
                int prevSlot = mc.player.getInventory().getSelectedSlot();
                if (autoGlowstoneSetting.isEnabled() && selectHotbar(Items.GLOWSTONE)) {
                    BlockHitResult chargeHit = new BlockHitResult(Vec3d.ofCenter(aimed), Direction.UP, aimed, false);
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, chargeHit);
                    if (swingSetting.isEnabled()) mc.player.swingHand(Hand.MAIN_HAND);
                }
                if (instantExplodeSetting.isEnabled()) {
                    selectNonGlowstone();
                    BlockHitResult explodeHit = new BlockHitResult(Vec3d.ofCenter(aimed), Direction.UP, aimed, false);
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, explodeHit);
                    if (swingSetting.isEnabled()) mc.player.swingHand(Hand.MAIN_HAND);
                }
                mc.player.getInventory().setSelectedSlot(prevSlot);
                return;
            }
            mc.interactionManager.interactBlock(mc.player, anchorHand, bhr);
            if (swingSetting.isEnabled()) mc.player.swingHand(anchorHand);
        }
    }

    private boolean selectHotbar(Item item) {
        if (mc.player == null) return false;
        if (mc.player.getOffHandStack().isOf(item)) return true;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) {
                mc.player.getInventory().setSelectedSlot(i);
                return true;
            }
        }
        return false;
    }

    private void selectNonGlowstone() {
        if (mc.player == null) return;
        for (int i = 0; i < 9; i++) {
            if (!mc.player.getInventory().getStack(i).isOf(Items.GLOWSTONE)) {
                mc.player.getInventory().setSelectedSlot(i);
                return;
            }
        }
    }
}
