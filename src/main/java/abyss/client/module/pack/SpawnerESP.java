package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class SpawnerESP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("SpawnerRange", 48, 8, 128, 8));

    public SpawnerESP() {
        super("SpawnerESP", "SpawnerESP (ESP)", Category.ESP);
        addSetting(Setting.bool("ShowSpawnerType", true));
        addSetting(Setting.bool("TracersToSpawner", false));
        addSetting(Setting.number("MaxSpawnerDist", 96, 16, 192, 16));
        setVietnamese("ESP lồng sinh quái", "Tùy chỉnh chi tiết cho ESP lồng sinh quái (SpawnerESP)");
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
