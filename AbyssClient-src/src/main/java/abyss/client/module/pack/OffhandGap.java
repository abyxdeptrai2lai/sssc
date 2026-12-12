package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class OffhandGap extends Module {
    private final Setting s0 = addAndReturn(Setting.number("GapHealth", 14, 2, 20, 1));
    private final Setting s1 = addAndReturn(Setting.bool("KeepTotem", true));

    public OffhandGap() {
        super("OffhandGap", "OffhandGap (PVP)", Category.PVP);
        addSetting(Setting.number("MinHealthToGap", 14, 1, 20, 1));
        addSetting(Setting.bool("RequireSwordInHand", true));
        addSetting(Setting.bool("PreferEnchantedGap", true));
        addSetting(Setting.bool("StopAtFullAbsorption", true));
        setVietnamese("Táo vàng tay trái", "Tùy chỉnh chi tiết cho Táo vàng tay trái (OffhandGap)");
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
