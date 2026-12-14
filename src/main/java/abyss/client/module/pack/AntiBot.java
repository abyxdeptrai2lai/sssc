package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AntiBot extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("CheckPing", true));
    private final Setting s1 = addAndReturn(Setting.bool("CheckInvisible", false));

    public AntiBot() {
        super("AntiBot", "AntiBot (PVP)", Category.PVP);
        addSetting(Setting.bool("CheckTabList", true));
        addSetting(Setting.bool("CheckEntityAge", true));
        addSetting(Setting.bool("CheckSwingHistory", false));
        addSetting(Setting.bool("IgnoreZeroPing", true));
        addSetting(Setting.number("MinAliveTicks", 40, 0, 200, 10));
        setVietnamese("Chống bot", "Tùy chỉnh chi tiết cho Chống bot (AntiBot)");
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
