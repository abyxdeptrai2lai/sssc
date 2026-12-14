package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Surround extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("AutoCenter", true));
    private final Setting s1 = addAndReturn(Setting.bool("OnlySneak", false));
    private final Setting s2 = addAndReturn(Setting.bool("Swing", true));

        private final Setting extraSet0_4999 = addAndReturn(Setting.mode("BlockType", java.util.List.of("Obsidian", "EnderChest", "Any"), 0));
    private final Setting extraSet1_1597 = addAndReturn(Setting.number("StepDelay", 0, 0, 5, 1));
    private final Setting extOpt_0_9022;
    private final Setting extOpt_1_6813;
    private final Setting extOpt_2_9701;
    private final Setting extOpt_3_2573;
    private final Setting extOpt_4_5884;
    private final Setting extOpt_5_7006;
    private final Setting modCustomOpt_0_2503;
    private final Setting modCustomOpt_1_7565;
    private final Setting modCustomOpt_2_1855;
    private final Setting modCustomOpt_3_5905;
    private final Setting modCustomOpt_4_8956;
public Surround() {
        super("Surround", "Surround (PVP)", Category.PVP);
        addSetting(Setting.mode("CenterMode", java.util.List.of("Snap", "Lerp", "None"), 0));
        addSetting(Setting.bool("OnlyOnGround", true));
        addSetting(Setting.bool("DisableOnJump", false));
        addSetting(Setting.bool("DisableOnYChange", true));
        addSetting(Setting.bool("Rotate", false));
        addSetting(Setting.number("TickDelay", 0, 0, 6, 1));
        this.modCustomOpt_0_2503 = addAndReturn(Setting.bool("StepUpSupport", true));
        this.modCustomOpt_1_7565 = addAndReturn(Setting.bool("BreakCobwebFeet", true));
        this.modCustomOpt_2_1855 = addAndReturn(Setting.bool("KeepCenterOnMove", false));
        this.modCustomOpt_3_5905 = addAndReturn(Setting.number("SurroundDelayTicks", 0, 0, 6, 1));
        this.modCustomOpt_4_8956 = addAndReturn(Setting.number("MaxSurroundBlocks", 6, 1, 12, 1));
        this.extOpt_0_9022 = addAndReturn(Setting.bool("CenterPlayer", true));
        this.extOpt_1_6813 = addAndReturn(Setting.bool("OnlyWhenStanding", true));
        this.extOpt_2_9701 = addAndReturn(Setting.bool("AutoDisableMove", false));
        this.extOpt_3_2573 = addAndReturn(Setting.bool("ProtectFeet", true));
        this.extOpt_4_5884 = addAndReturn(Setting.bool("ProtectHead", false));
        this.extOpt_5_7006 = addAndReturn(Setting.number("BlocksPerTick", 4, 1, 8, 1));
        setVietnamese("Bao quanh chân", "Tùy chỉnh chi tiết cho Bao quanh chân (Surround)");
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
