package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoBow extends Module {
    private final Setting s0 = addAndReturn(Setting.number("PullTicks", 20, 5, 25, 1));
    private final Setting s1 = addAndReturn(Setting.bool("AimTarget", true));

    public AutoBow() {
        super("AutoBow", "AutoBow (PVP)", Category.PVP);
        addSetting(Setting.number("ChargeTicks", 20, 4, 22, 1));
        addSetting(Setting.bool("AutoAimBow", false));
        addSetting(Setting.bool("PredictTarget", true));
        setVietnamese("Tự bắn cung", "Tùy chỉnh chi tiết cho Tự bắn cung (AutoBow)");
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
