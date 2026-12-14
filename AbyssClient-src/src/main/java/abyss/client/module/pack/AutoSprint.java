package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoSprint extends Module {
    private final Setting omniSprintSetting = addAndReturn(Setting.bool("OmniSprint", false));
    private final Setting keepSprintSetting = addAndReturn(Setting.bool("KeepSprint", true));
    private final Setting sprintInWaterSetting = addAndReturn(Setting.bool("SprintInWater", false));
    private final Setting sprintWhileHungrySetting = addAndReturn(Setting.bool("SprintWhileHungry", false));
    private final Setting stopOnSneakSetting = addAndReturn(Setting.bool("StopOnSneak", true));

    private boolean wasSprintKeyPressed;
    private boolean wasSprinting;

    public AutoSprint() {
        super("AutoSprint", "Toggle Sprint: automatically sprints whenever moving (Meteor/Wurst logic)", Category.SURVIVAL);
        addSetting(Setting.bool("OmniDirection", false));
        addSetting(Setting.bool("InLiquid", false));
        addSetting(Setting.bool("WhileHungry", false));
        setVietnamese("Tự chạy nhanh (Toggle)", "Tự động bật và giữ trạng thái chạy nhanh liên tục khi di chuyển");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    protected void onEnable() {
        if (mc == null || mc.options == null || mc.player == null) return;
        wasSprintKeyPressed = mc.options.sprintKey.isPressed();
        wasSprinting = mc.player.isSprinting();
    }

    @Override
    protected void onDisable() {
        if (mc != null && mc.options != null) {
            mc.options.sprintKey.setPressed(wasSprintKeyPressed);
        }
        if (mc != null && mc.player != null) {
            mc.player.setSprinting(wasSprinting);
        }
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.options == null) return;

        if (stopOnSneakSetting.isEnabled() && mc.player.isSneaking()) {
            mc.options.sprintKey.setPressed(false);
            mc.player.setSprinting(false);
            return;
        }

        if (!sprintInWaterSetting.isEnabled() && (mc.player.isTouchingWater() || mc.player.isSubmergedInWater())) {
            mc.options.sprintKey.setPressed(false);
            mc.player.setSprinting(false);
            return;
        }

        if (!sprintWhileHungrySetting.isEnabled() && mc.player.getHungerManager().getFoodLevel() <= 6) {
            mc.options.sprintKey.setPressed(false);
            mc.player.setSprinting(false);
            return;
        }

        boolean moving = omniSprintSetting.isEnabled()
            ? (mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0)
            : (mc.player.forwardSpeed > 0);

        if (moving) {
            mc.options.sprintKey.setPressed(true);
            if (!mc.player.horizontalCollision || keepSprintSetting.isEnabled()) {
                mc.player.setSprinting(true);
            }
        } else {
            mc.options.sprintKey.setPressed(false);
            mc.player.setSprinting(false);
        }
    }
}
