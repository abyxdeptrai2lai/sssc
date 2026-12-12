package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class SelfTrap extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("HeadCover", true));
    private final Setting s1 = addAndReturn(Setting.bool("OnlySafe", true));

    public SelfTrap() {
        super("SelfTrap", "SelfTrap (PVP)", Category.PVP);
        addSetting(Setting.mode("TrapMode", java.util.List.of("FullBox", "HeadOnly", "AntiStep"), 0));
        addSetting(Setting.bool("CenterPlayer", true));
        addSetting(Setting.bool("OnlyObsidian", true));
        addSetting(Setting.bool("RotatePlace", false));
        addSetting(Setting.number("BlocksPerTick", 3, 1, 8, 1));
        setVietnamese("Tự bẫy thân", "Tùy chỉnh chi tiết cho Tự bẫy thân (SelfTrap)");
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
