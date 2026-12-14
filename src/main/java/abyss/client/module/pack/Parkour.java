package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Parkour extends Module {
    private final Setting edgeDistancePctSetting = addAndReturn(Setting.number("EdgeDistancePct", 15, 5, 45, 5));
    private final Setting onlyWhenSprintingSetting = addAndReturn(Setting.bool("OnlyWhenSprinting", false));

    public Parkour() {
        super("Parkour", "Automatically jumps at the edge of blocks", Category.SURVIVAL);
        setVietnamese("Tự nhảy mép (Parkour)", "Tự động bật nhảy ngay mép khối");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) return;
        if (!mc.player.isOnGround() || mc.player.isSneaking()) return;
        if (onlyWhenSprintingSetting.isEnabled() && !mc.player.isSprinting()) return;
        boolean moving = mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
        if (!moving) return;

        double shrink = 0.30 - (edgeDistancePctSetting.getValue() * 0.004);
        shrink = Math.max(0.05, Math.min(0.28, shrink));
        if (mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0, -0.5, 0).contract(shrink, 0, shrink))) {
            mc.player.jump();
        }
    }
}
