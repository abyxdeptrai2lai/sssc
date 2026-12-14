package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class ElytraFly extends Module {
    private final Setting s0 = addAndReturn(Setting.number("GlideSpeed", 2, 1, 8, 1));
    private final Setting s1 = addAndReturn(Setting.bool("AutoBoost", true));

    public ElytraFly() {
        super("ElytraFly", "ElytraFly (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.mode("FlyStyle", java.util.List.of("Control", "Boost", "Packet"), 0));
        addSetting(Setting.number("CruiseSpeed", 2, 1, 10, 1));
        addSetting(Setting.number("VerticalClimb", 2, 1, 8, 1));
        addSetting(Setting.bool("AutoTakeoff", true));
        addSetting(Setting.bool("AutoFirework", false));
        addSetting(Setting.number("FireworkDelaySec", 3, 1, 10, 1));
        setVietnamese("Bay cánh Elytra", "Tùy chỉnh chi tiết cho Bay cánh Elytra (ElytraFly)");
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
