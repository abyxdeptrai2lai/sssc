package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class HoleFiller extends Module {
    private final Setting s0 = addAndReturn(Setting.number("HoleRange", 4, 1, 6, 1));
    private final Setting s1 = addAndReturn(Setting.bool("Swing", true));

        private final Setting extraSet0_6169 = addAndReturn(Setting.bool("DoubleHole", true));
    private final Setting extraSet1_6884 = addAndReturn(Setting.number("PlaceDelay", 0, 0, 6, 1));
    private final Setting extOpt_0_5006;
    private final Setting extOpt_1_781;
    private final Setting extOpt_2_3607;
    private final Setting extOpt_3_7921;
    private final Setting modCustomOpt_0_3583;
    private final Setting modCustomOpt_1_726;
    private final Setting modCustomOpt_2_4049;
    private final Setting modCustomOpt_3_1818;
    private final Setting modCustomOpt_4_6318;
public HoleFiller() {
        super("HoleFiller", "HoleFiller (PVP)", Category.PVP);
        addSetting(Setting.bool("SingleHoles", true));
        addSetting(Setting.bool("DoubleHoles", true));
        addSetting(Setting.bool("SelfHoleSkip", true));
        addSetting(Setting.bool("Rotate", false));
        addSetting(Setting.number("HorizontalRange", 4, 1, 7, 1));
        addSetting(Setting.number("VerticalRange", 3, 1, 6, 1));
        addSetting(Setting.number("MaxPerTick", 2, 1, 8, 1));
        this.modCustomOpt_0_3583 = addAndReturn(Setting.bool("PreferObsidianHole", true));
        this.modCustomOpt_1_726 = addAndReturn(Setting.bool("SkipOccupiedHole", true));
        this.modCustomOpt_2_4049 = addAndReturn(Setting.bool("RotateFill", false));
        this.modCustomOpt_3_1818 = addAndReturn(Setting.number("FillRadius", 4, 1, 7, 1));
        this.modCustomOpt_4_6318 = addAndReturn(Setting.number("FillDelayTicks", 0, 0, 8, 1));
        this.extOpt_0_5006 = addAndReturn(Setting.bool("FillSingleHole", true));
        this.extOpt_1_781 = addAndReturn(Setting.bool("FillDoubleHole", true));
        this.extOpt_2_3607 = addAndReturn(Setting.bool("IgnoreSelfHole", true));
        this.extOpt_3_7921 = addAndReturn(Setting.number("MaxHolesTick", 2, 1, 8, 1));
        setVietnamese("Lấp hố", "Tùy chỉnh chi tiết cho Lấp hố (HoleFiller)");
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
