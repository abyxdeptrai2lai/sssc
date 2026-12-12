package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Tracers extends Module {
    private final Setting s0 = addAndReturn(Setting.number("TracerRange", 64, 16, 256, 16));
    private final Setting s1 = addAndReturn(Setting.bool("PlayersOnly", true));

    public Tracers() {
        super("Tracers", "Tracers (ESP)", Category.ESP);
        addSetting(Setting.bool("TracePlayers", true));
        addSetting(Setting.bool("TraceHostiles", false));
        addSetting(Setting.bool("TracePassives", false));
        addSetting(Setting.bool("DistanceColor", true));
        addSetting(Setting.number("MaxTraceDist", 128, 16, 256, 16));
        setVietnamese("Vẽ đường dẫn", "Tùy chỉnh chi tiết cho Vẽ đường dẫn (Tracers)");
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
