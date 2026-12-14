package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AntiAFK extends Module {
    private final Setting rotateView = addAndReturn(Setting.bool("RotateView", true));
    private final Setting hopJump = addAndReturn(Setting.bool("HopJump", false));
    private final Setting intervalTicks = addAndReturn(Setting.number("IntervalTicks", 80, 20, 600, 20));

    private int tickCounter = 0;

    public AntiAFK() {
        super("AntiAFK", "Optional periodic look movement or jump while idle", Category.MISC);
        setVietnamese("Chống AFK", "Tùy chọn xoay góc nhìn hoặc nhảy theo chu kỳ");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) return;

        tickCounter++;
        if (tickCounter < Math.max(20, intervalTicks.getValue())) return;
        tickCounter = 0;

        if (rotateView.isEnabled()) {
            mc.player.setYaw(mc.player.getYaw() + 8.0f);
        }
        if (hopJump.isEnabled() && mc.player.isOnGround()) {
            mc.player.jump();
        }
    }

    @Override
    protected void onDisable() {
        tickCounter = 0;
    }
}
