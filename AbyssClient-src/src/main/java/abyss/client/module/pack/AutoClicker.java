package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.screen.ScreenHandler;
import java.util.List;
import java.util.Random;

public class AutoClicker extends Module {
    private final Setting cps = addAndReturn(Setting.number("CPS", 12, 1, 20, 1));
    private final Setting onlyHold = addAndReturn(Setting.bool("OnlyHold", true));
    private final Setting randomize = addAndReturn(Setting.bool("Randomize", true));
    private final Setting clickButton = addAndReturn(Setting.mode("ClickButton", List.of("Left", "Right", "Both"), 0));
    private final Setting breakBlocksPause = addAndReturn(Setting.bool("BreakBlocksPause", true));
    private final Setting pauseInInventory = addAndReturn(Setting.bool("PauseInInventory", true));
    private final Setting pauseWhenEating = addAndReturn(Setting.bool("PauseWhenEating", true));

    private final Random random = new Random();
    private int tickDelay;

    public AutoClicker() {
        super("AutoClicker", "Repeats the selected mouse action at a configurable tick rate", Category.PVP);
        setVietnamese("Tự click chuột", "Tự lặp thao tác trái/phải theo tốc độ đã cài đặt");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.options == null
                || mc.interactionManager == null) return;
        if (onlyHold.isEnabled() && !mc.options.attackKey.isPressed()
                && !mc.options.useKey.isPressed()) return;
        if (pauseInInventory.isEnabled() && mc.currentScreen != null) return;
        if (pauseWhenEating.isEnabled() && mc.player.isUsingItem()) return;
        if (breakBlocksPause.isEnabled() && mc.crosshairTarget != null
                && mc.crosshairTarget.getType() == HitResult.Type.BLOCK
                && mc.options.attackKey.isPressed()) return;

        if (tickDelay > 0) { tickDelay--; return; }

        int rate = Math.max(1, Math.min(20, cps.getValue()));
        if (randomize.isEnabled()) rate = Math.max(1, Math.min(20, rate + random.nextInt(3) - 1));
        tickDelay = Math.max(0, 20 / rate - 1);

        int mode = clickButton.getModeIndex();
        if (mode == 0 || mode == 2) performLeftClick();
        if (mode == 1 || mode == 2) performRightClick();
    }

    private void performLeftClick() {
        if (!mc.options.attackKey.isPressed() && onlyHold.isEnabled()) return;
        if (mc.crosshairTarget == null) return;
        if (mc.crosshairTarget instanceof EntityHitResult entityHit) {
            Entity target = entityHit.getEntity();
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        } else if (mc.crosshairTarget instanceof BlockHitResult blockHit) {
            mc.interactionManager.attackBlock(blockHit.getBlockPos(), blockHit.getSide());
            mc.interactionManager.updateBlockBreakingProgress(blockHit.getBlockPos(), blockHit.getSide());
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private void performRightClick() {
        if (!mc.options.useKey.isPressed() && onlyHold.isEnabled()) return;
        if (mc.crosshairTarget instanceof BlockHitResult blockHit) {
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockHit);
        } else {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        }
    }

    @Override
    protected void onDisable() {
        tickDelay = 0;
    }
}
