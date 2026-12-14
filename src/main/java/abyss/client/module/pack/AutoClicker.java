package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoClicker extends Module {
    private final Setting s0 = addAndReturn(Setting.number("CPS", 12, 1, 30, 1));
    private final Setting s1 = addAndReturn(Setting.bool("OnlyHold", true));
    private final Setting s2 = addAndReturn(Setting.bool("Randomize", true));

        private final Setting modCustomOpt_0_6731;
    private final Setting modCustomOpt_1_2769;
    private final Setting modCustomOpt_2_8311;
    private final Setting modCustomOpt_3_7980;
    private final Setting modCustomOpt_4_1819;
public AutoClicker() {
        super("AutoClicker", "AutoClicker (PVP)", Category.PVP);
        addSetting(Setting.mode("ClickButton", java.util.List.of("Left", "Right", "Both"), 0));
        addSetting(Setting.number("MinCPS", 9, 1, 20, 1));
        addSetting(Setting.number("MaxCPS", 14, 1, 25, 1));
        addSetting(Setting.bool("HoldToClick", true));
        addSetting(Setting.bool("BreakBlocksPause", true));
        addSetting(Setting.bool("JitterClick", false));
        this.modCustomOpt_0_6731 = addAndReturn(Setting.bool("SmartBurst", true));
        this.modCustomOpt_1_2769 = addAndReturn(Setting.bool("PauseInInventory", true));
        this.modCustomOpt_2_8311 = addAndReturn(Setting.bool("PauseWhenEating", true));
        this.modCustomOpt_3_7980 = addAndReturn(Setting.number("BurstLength", 6, 1, 25, 1));
        this.modCustomOpt_4_1819 = addAndReturn(Setting.number("BurstPauseTicks", 2, 0, 15, 1));
        setVietnamese("Tự click chuột", "Tùy chỉnh chi tiết cho Tự click chuột (AutoClicker)");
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
