package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoReplenish extends Module {
    private final Setting s0 = addAndReturn(Setting.number("RefillAt", 8, 1, 32, 1));
    private final Setting s1 = addAndReturn(Setting.bool("HotbarOnly", false));

    public AutoReplenish() {
        super("AutoReplenish", "AutoReplenish (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.number("RefillThreshold", 16, 1, 63, 1));
        addSetting(Setting.bool("RefillTotems", true));
        addSetting(Setting.bool("RefillPearls", true));
        addSetting(Setting.bool("RefillCrystals", true));
        addSetting(Setting.bool("RefillBlocks", true));
        addSetting(Setting.number("RefillDelayTicks", 1, 0, 6, 1));
        setVietnamese("Tự bù vật phẩm", "Tùy chỉnh chi tiết cho Tự bù vật phẩm (AutoReplenish)");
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
