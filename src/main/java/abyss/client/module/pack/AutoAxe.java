package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoAxe extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("BreakShield", true));
    private final Setting s1 = addAndReturn(Setting.bool("ReturnSlot", true));

    public AutoAxe() {
        super("AutoAxe", "AutoAxe (PVP)", Category.PVP);
        addSetting(Setting.bool("OnlyWhenShielding", true));
        addSetting(Setting.bool("PreferEfficiency", true));
        addSetting(Setting.bool("SwitchBackAfterHit", true));
        setVietnamese("Tự chọn rìu", "Tùy chỉnh chi tiết cho Tự chọn rìu (AutoAxe)");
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
