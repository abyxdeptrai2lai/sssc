package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class TimeChanger extends Module {
    private final Setting s0 = addAndReturn(Setting.number("CustomTime", 6000, 0, 24000, 1000));
    private final Setting s1 = addAndReturn(Setting.mode("TimePreset", java.util.List.of("Day", "Noon", "Sunset", "Night"), 0));

    public TimeChanger() {
        super("TimeChanger", "TimeChanger (ESP)", Category.ESP);
        addSetting(Setting.number("WorldTime", 6000, 0, 24000, 1000));
        setVietnamese("Đổi giờ cá nhân", "Tùy chỉnh chi tiết cho Đổi giờ cá nhân (TimeChanger)");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
