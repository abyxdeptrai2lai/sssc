package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class NoSlow extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("NoSlowEat", true));
    private final Setting s1 = addAndReturn(Setting.bool("NoSlowShield", true));
    private final Setting s2 = addAndReturn(Setting.bool("NoSlowWeb", true));

    public NoSlow() {
        super("NoSlow", "NoSlow (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.bool("EatingNoSlow", true));
        addSetting(Setting.bool("ShieldNoSlow", true));
        addSetting(Setting.bool("BowNoSlow", true));
        addSetting(Setting.bool("SoulSandNoSlow", true));
        addSetting(Setting.bool("CobwebNoSlow", true));
        addSetting(Setting.bool("StrictNCPBypass", false));
        setVietnamese("Chống làm chậm", "Tùy chỉnh chi tiết cho Chống làm chậm (NoSlow)");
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
