package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoMine extends Module {
    private final Setting s0 = addAndReturn(Setting.number("MineRange", 5, 1, 8, 1));
    private final Setting s1 = addAndReturn(Setting.bool("AutoTool", true));
    private final Setting s2 = addAndReturn(Setting.bool("SwingArm", true));

        private final Setting extOpt_0_7950;
    private final Setting extOpt_1_8285;
    private final Setting extOpt_2_6995;
    private final Setting extOpt_3_6380;
    private final Setting extOpt_4_659;
    private final Setting modCustomOpt_0_1791;
    private final Setting modCustomOpt_1_54;
    private final Setting modCustomOpt_2_1091;
    private final Setting modCustomOpt_3_195;
    private final Setting modCustomOpt_4_9816;
public AutoMine() {
        super("AutoMine", "AutoMine (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.mode("MineMode", java.util.List.of("Normal", "Packet", "Instant"), 0));
        addSetting(Setting.bool("Rotate", true));
        addSetting(Setting.bool("Swing", true));
        addSetting(Setting.bool("AutoSwitch", true));
        addSetting(Setting.bool("SwitchBack", true));
        addSetting(Setting.bool("IgnoreAir", true));
        addSetting(Setting.number("Range", 5, 1, 7, 1));
        addSetting(Setting.number("DelayTicks", 0, 0, 10, 1));
        this.modCustomOpt_0_1791 = addAndReturn(Setting.bool("MineNearestOre", false));
        this.modCustomOpt_1_54 = addAndReturn(Setting.bool("MineTargetedBlock", true));
        this.modCustomOpt_2_1091 = addAndReturn(Setting.bool("AutoRemine", true));
        this.modCustomOpt_3_195 = addAndReturn(Setting.number("MineReach", 5, 1, 8, 1));
        this.modCustomOpt_4_9816 = addAndReturn(Setting.number("RemineDelayTicks", 1, 0, 10, 1));
        this.extOpt_0_7950 = addAndReturn(Setting.bool("InstantPacketMine", false));
        this.extOpt_1_8285 = addAndReturn(Setting.bool("IgnoreUnbreakable", true));
        this.extOpt_2_6995 = addAndReturn(Setting.bool("RotateMine", true));
        this.extOpt_3_6380 = addAndReturn(Setting.number("MineCooldown", 0, 0, 10, 1));
        this.extOpt_4_659 = addAndReturn(Setting.bool("StopOnHurt", false));
        setVietnamese("Tự đào block", "Tùy chỉnh chi tiết cho Tự đào block (AutoMine)");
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
