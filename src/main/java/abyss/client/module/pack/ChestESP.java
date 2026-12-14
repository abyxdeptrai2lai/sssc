package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class ChestESP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("ChestRange", 48, 8, 128, 8));
    private final Setting s1 = addAndReturn(Setting.bool("IncludeShulker", true));
    private final Setting s2 = addAndReturn(Setting.bool("IncludeBarrels", true));

        private final Setting extraSet0_9038 = addAndReturn(Setting.bool("IncludeEnderChest", true));
    private final Setting extraSet1_8057 = addAndReturn(Setting.bool("OutlineOnly", false));
    private final Setting modCustomOpt_0_1565;
    private final Setting modCustomOpt_1_9290;
    private final Setting modCustomOpt_2_7843;
    private final Setting modCustomOpt_3_6680;
    private final Setting modCustomOpt_4_1252;
    private final Setting modCustomOpt_5_9017;
public ChestESP() {
        super("ChestESP", "ChestESP (ESP)", Category.ESP);
        addSetting(Setting.bool("Chests", true));
        addSetting(Setting.bool("TrappedChests", true));
        addSetting(Setting.bool("EnderChests", true));
        addSetting(Setting.bool("Barrels", true));
        addSetting(Setting.bool("Shulkers", true));
        addSetting(Setting.bool("Tracers", false));
        addSetting(Setting.number("MaxDistance", 64, 16, 192, 16));
        this.modCustomOpt_0_1565 = addAndReturn(Setting.bool("ChestNormal", true));
        this.modCustomOpt_1_9290 = addAndReturn(Setting.bool("ChestTrapped", true));
        this.modCustomOpt_2_7843 = addAndReturn(Setting.bool("ChestEnder", true));
        this.modCustomOpt_3_6680 = addAndReturn(Setting.bool("ChestBarrel", true));
        this.modCustomOpt_4_1252 = addAndReturn(Setting.bool("ChestShulker", true));
        this.modCustomOpt_5_9017 = addAndReturn(Setting.number("ChestEspMaxDist", 64, 16, 192, 16));
        setVietnamese("ESP rương đồ", "Tùy chỉnh chi tiết cho ESP rương đồ (ChestESP)");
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
