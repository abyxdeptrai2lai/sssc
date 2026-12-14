package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class MobESP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("MobRange", 96, 16, 256, 16));
    private final Setting s1 = addAndReturn(Setting.bool("HostileOnly", false));

    public MobESP() {
        super("MobESP", "MobESP (ESP)", Category.ESP);
        addSetting(Setting.bool("HostileMobs", true));
        addSetting(Setting.bool("PassiveMobs", false));
        addSetting(Setting.bool("ShowHealth", true));
        addSetting(Setting.number("MaxMobDist", 128, 16, 256, 16));
        setVietnamese("ESP quái/thú", "Tùy chỉnh chi tiết cho ESP quái/thú (MobESP)");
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
