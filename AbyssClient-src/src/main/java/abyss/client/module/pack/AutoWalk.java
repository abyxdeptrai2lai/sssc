package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;

public class AutoWalk extends Module {
    private final Setting walkDirectionSetting = addAndReturn(Setting.mode("WalkDirection", List.of("Forward", "Backward", "Left", "Right"), 0));
    private final Setting autoJumpObstacleSetting = addAndReturn(Setting.bool("AutoJumpObstacle", true));

    private boolean wasForwardPressed;
    private boolean wasBackPressed;
    private boolean wasLeftPressed;
    private boolean wasRightPressed;

    public AutoWalk() {
        super("AutoWalk", "Automatically walks in the chosen direction", Category.SURVIVAL);
        setVietnamese("Tự động đi bộ", "Tự động bước đi theo hướng đã chọn");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    protected void onEnable() {
        if (mc == null || mc.options == null) return;
        wasForwardPressed = mc.options.forwardKey.isPressed();
        wasBackPressed = mc.options.backKey.isPressed();
        wasLeftPressed = mc.options.leftKey.isPressed();
        wasRightPressed = mc.options.rightKey.isPressed();
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.options == null) return;
        clearKeys();
        String dir = walkDirectionSetting.formatValue();
        switch (dir) {
            case "Backward" -> mc.options.backKey.setPressed(true);
            case "Left" -> mc.options.leftKey.setPressed(true);
            case "Right" -> mc.options.rightKey.setPressed(true);
            default -> mc.options.forwardKey.setPressed(true);
        }
        if (autoJumpObstacleSetting.isEnabled() && mc.player.horizontalCollision && mc.player.isOnGround()) {
            mc.player.jump();
        }
    }

    @Override
    protected void onDisable() {
        if (mc == null || mc.options == null) return;
        mc.options.forwardKey.setPressed(wasForwardPressed);
        mc.options.backKey.setPressed(wasBackPressed);
        mc.options.leftKey.setPressed(wasLeftPressed);
        mc.options.rightKey.setPressed(wasRightPressed);
    }

    private void clearKeys() {
        if (mc == null || mc.options == null) return;
        mc.options.forwardKey.setPressed(false);
        mc.options.backKey.setPressed(false);
        mc.options.leftKey.setPressed(false);
        mc.options.rightKey.setPressed(false);
    }
}
