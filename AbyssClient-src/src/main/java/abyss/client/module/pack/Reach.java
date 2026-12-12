package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Reach extends Module {
    private final Setting s0 = addAndReturn(Setting.number("ExtraReach", 1, 0, 4, 1));

    public Reach() {
        super("Reach", "Reach (PVP)", Category.PVP);
        addSetting(Setting.number("EntityReachPct", 115, 100, 200, 5));
        addSetting(Setting.number("BlockReachPct", 120, 100, 200, 5));
        addSetting(Setting.bool("CreativeBypass", false));
        setVietnamese("Tăng tầm đánh", "Tùy chỉnh chi tiết cho Tăng tầm đánh (Reach)");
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
