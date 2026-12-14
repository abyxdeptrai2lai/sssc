package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class TriggerBot extends Module {
    private final Setting s0 = addAndReturn(Setting.number("HitRange", 4, 1, 7, 1));
    private final Setting s1 = addAndReturn(Setting.bool("CritOnly", false));
    private final Setting s2 = addAndReturn(Setting.number("ReactionMs", 40, 0, 250, 10));

        private final Setting modCustomOpt_0_8512;
    private final Setting modCustomOpt_1_1499;
    private final Setting modCustomOpt_2_7668;
    private final Setting modCustomOpt_3_3331;
    private final Setting modCustomOpt_4_1163;
public TriggerBot() {
        super("TriggerBot", "TriggerBot (PVP)", Category.PVP);
        addSetting(Setting.bool("OnlyWhenCritting", false));
        addSetting(Setting.bool("RequireWeapon", false));
        addSetting(Setting.bool("IgnoreTeammates", true));
        addSetting(Setting.number("ExtraDelayMs", 10, 0, 200, 5));
        addSetting(Setting.number("HitProbabilityPct", 100, 20, 100, 5));
        this.modCustomOpt_0_8512 = addAndReturn(Setting.bool("CheckCritReady", true));
        this.modCustomOpt_1_1499 = addAndReturn(Setting.bool("CheckShieldBreak", false));
        this.modCustomOpt_2_7668 = addAndReturn(Setting.bool("IgnoreInvisible", true));
        this.modCustomOpt_3_3331 = addAndReturn(Setting.number("TriggerFov", 18, 2, 60, 2));
        this.modCustomOpt_4_1163 = addAndReturn(Setting.number("TriggerDelayTicks", 0, 0, 10, 1));
        setVietnamese("Tự đánh khi ngắm", "Tùy chỉnh chi tiết cho Tự đánh khi ngắm (TriggerBot)");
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
