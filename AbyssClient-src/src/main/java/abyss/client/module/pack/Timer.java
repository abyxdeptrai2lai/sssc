package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Timer extends Module {
    private final Setting s0 = addAndReturn(Setting.number("TickMultiplier", 100, 50, 200, 10));
    private final Setting s1 = addAndReturn(Setting.bool("SafeCap", true));

        private final Setting extraSet0_846 = addAndReturn(Setting.mode("TickMode", java.util.List.of("Multiply", "Pulse"), 0));
    private final Setting extraSet1_8791 = addAndReturn(Setting.bool("SmoothSync", true));
    private final Setting modCustomOpt_0_1002;
    private final Setting modCustomOpt_1_2037;
    private final Setting modCustomOpt_2_2656;
    private final Setting modCustomOpt_3_3143;
public Timer() {
        super("Timer", "Timer (EXPLOIT)", Category.EXPLOIT);
        addSetting(Setting.number("SpeedPct", 100, 10, 300, 5));
        addSetting(Setting.bool("PauseInMenu", true));
        this.modCustomOpt_0_1002 = addAndReturn(Setting.bool("ResetOnDisable", true));
        this.modCustomOpt_1_2037 = addAndReturn(Setting.bool("LimitHighTimer", true));
        this.modCustomOpt_2_2656 = addAndReturn(Setting.number("TimerSpeedPct", 100, 20, 250, 5));
        this.modCustomOpt_3_3143 = addAndReturn(Setting.number("TimerPulseTicks", 10, 1, 40, 1));
        setVietnamese("Tăng/giảm nhịp Tick", "Tùy chỉnh chi tiết cho Tăng/giảm nhịp Tick (Timer)");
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
