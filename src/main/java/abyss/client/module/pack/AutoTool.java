package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoTool extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("SwitchBack", true));
    private final Setting s1 = addAndReturn(Setting.bool("PreferSilk", false));

    public AutoTool() {
        super("AutoTool", "AutoTool (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.bool("PreferSilkTouch", false));
        addSetting(Setting.bool("PreferFortune", true));
        addSetting(Setting.bool("AntiBreakSave", true));
        addSetting(Setting.number("SaveDurability", 10, 1, 50, 2));
        addSetting(Setting.bool("SwitchBackAfterBreak", true));
        setVietnamese("Tự chọn công cụ", "Tùy chỉnh chi tiết cho Tự chọn công cụ (AutoTool)");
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
