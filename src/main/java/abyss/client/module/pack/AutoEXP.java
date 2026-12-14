package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoEXP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("RepairBelow", 80, 10, 100, 10));
    private final Setting s1 = addAndReturn(Setting.bool("RestoreSlot", true));

    public AutoEXP() {
        super("AutoEXP", "AutoEXP (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.number("MinDurabilityPct", 75, 10, 99, 5));
        addSetting(Setting.number("ThrowDelayTicks", 1, 0, 5, 1));
        addSetting(Setting.bool("LookDownFeet", true));
        addSetting(Setting.bool("StopWhenFull", true));
        addSetting(Setting.bool("AutoSwitchBack", true));
        setVietnamese("Tự ném EXP", "Tùy chỉnh chi tiết cho Tự ném EXP (AutoEXP)");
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
