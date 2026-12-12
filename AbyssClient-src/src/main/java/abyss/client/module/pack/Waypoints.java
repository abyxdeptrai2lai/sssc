package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Waypoints extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("ShowCoords", true));
    private final Setting s1 = addAndReturn(Setting.number("MaxWaypoints", 20, 5, 100, 5));

    public Waypoints() {
        super("Waypoints", "Waypoints (ESP)", Category.ESP);
        addSetting(Setting.bool("AutoDeathWaypoint", true));
        addSetting(Setting.bool("ShowBeam", true));
        setVietnamese("Điểm đánh dấu", "Tùy chỉnh chi tiết cho Điểm đánh dấu (Waypoints)");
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
