package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class CrystalESP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("CrystalRange", 32, 8, 96, 8));
    private final Setting s1 = addAndReturn(Setting.bool("ShowDamage", true));

    public CrystalESP() {
        super("CrystalESP", "CrystalESP (ESP)", Category.ESP);
        addSetting(Setting.bool("ShowDamageEstimate", true));
        addSetting(Setting.bool("HighlightLethal", true));
        addSetting(Setting.number("MaxCrystalDist", 24, 6, 64, 6));
        setVietnamese("ESP Crystal", "Tùy chỉnh chi tiết cho ESP Crystal (CrystalESP)");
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
