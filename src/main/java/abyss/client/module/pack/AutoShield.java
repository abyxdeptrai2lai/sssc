package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoShield extends Module {
    private final Setting s0 = addAndReturn(Setting.number("HealthTrigger", 12, 2, 20, 1));
    private final Setting s1 = addAndReturn(Setting.bool("BlockExplosions", true));

    public AutoShield() {
        super("AutoShield", "AutoShield (PVP)", Category.PVP);
        addSetting(Setting.number("TriggerRange", 4, 2, 8, 1));
        addSetting(Setting.bool("BlockArrows", true));
        addSetting(Setting.bool("BlockMelee", true));
        setVietnamese("Tự giơ khiên", "Tùy chỉnh chi tiết cho Tự giơ khiên (AutoShield)");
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
