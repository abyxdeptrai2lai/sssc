package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class BedESP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("BedRange", 48, 8, 128, 8));

    public BedESP() {
        super("BedESP", "BedESP (ESP)", Category.ESP);
        addSetting(Setting.bool("ShowDistance", true));
        addSetting(Setting.bool("TracersToBed", false));
        addSetting(Setting.number("MaxBedDist", 64, 16, 192, 16));
        setVietnamese("ESP giường", "Tùy chỉnh chi tiết cho ESP giường (BedESP)");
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
