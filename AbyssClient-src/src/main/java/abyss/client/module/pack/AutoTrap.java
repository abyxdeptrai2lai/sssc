package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoTrap extends Module {
    private final Setting s0 = addAndReturn(Setting.number("TrapRange", 4, 1, 7, 1));
    private final Setting s1 = addAndReturn(Setting.bool("TopBlock", true));

    public AutoTrap() {
        super("AutoTrap", "AutoTrap (PVP)", Category.PVP);
        addSetting(Setting.mode("TrapShape", java.util.List.of("FullCage", "HeadCover", "FeetLock"), 0));
        addSetting(Setting.number("TargetRange", 5, 2, 7, 1));
        addSetting(Setting.bool("OnlyObsidian", true));
        addSetting(Setting.bool("RotatePlace", false));
        addSetting(Setting.number("BlocksPerTick", 3, 1, 8, 1));
        setVietnamese("Tự bẫy địch", "Tùy chỉnh chi tiết cho Tự bẫy địch (AutoTrap)");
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
