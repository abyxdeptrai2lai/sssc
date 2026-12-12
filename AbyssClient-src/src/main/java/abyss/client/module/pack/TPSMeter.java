package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class TPSMeter extends Module {
    private final Setting s0 = addAndReturn(Setting.number("SampleWindow", 20, 5, 100, 5));
    private final Setting s1 = addAndReturn(Setting.bool("ShowPing", true));

    public TPSMeter() {
        super("TPSMeter", "TPSMeter (MISC)", Category.MISC);
        addSetting(Setting.bool("ShowInHud", true));
        addSetting(Setting.number("SampleSeconds", 5, 1, 20, 1));
        setVietnamese("Đo TPS server", "Tùy chỉnh chi tiết cho Đo TPS server (TPSMeter)");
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
