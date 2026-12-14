package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Nametags extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("ShowHealth", true));
    private final Setting s1 = addAndReturn(Setting.bool("ShowDistance", true));
    private final Setting s2 = addAndReturn(Setting.number("TagScale", 100, 50, 200, 10));

        private final Setting extraSet0_3616 = addAndReturn(Setting.bool("ShowPing", true));
    private final Setting extraSet1_3187 = addAndReturn(Setting.bool("ShowHeldItem", true));
    private final Setting extOpt_0_4905;
    private final Setting extOpt_1_1289;
    private final Setting extOpt_2_6177;
    private final Setting extOpt_3_5276;
    private final Setting modCustomOpt_0_8561;
    private final Setting modCustomOpt_1_3077;
    private final Setting modCustomOpt_2_5676;
    private final Setting modCustomOpt_3_4603;
    private final Setting modCustomOpt_4_671;
    private final Setting modCustomOpt_5_7620;
public Nametags() {
        super("Nametags", "Nametags (ESP)", Category.ESP);
        addSetting(Setting.bool("Health", true));
        addSetting(Setting.bool("Distance", true));
        addSetting(Setting.bool("Ping", true));
        addSetting(Setting.bool("Gamemode", false));
        addSetting(Setting.bool("Items", true));
        addSetting(Setting.bool("Enchants", true));
        addSetting(Setting.bool("Background", true));
        addSetting(Setting.number("ScalePct", 100, 50, 200, 10));
        this.modCustomOpt_0_8561 = addAndReturn(Setting.bool("ShowHPNumber", true));
        this.modCustomOpt_1_3077 = addAndReturn(Setting.bool("ShowDistMeters", true));
        this.modCustomOpt_2_5676 = addAndReturn(Setting.bool("ShowPingMs", true));
        this.modCustomOpt_3_4603 = addAndReturn(Setting.bool("ShowMainHand", true));
        this.modCustomOpt_4_671 = addAndReturn(Setting.bool("ShowOffhand", true));
        this.modCustomOpt_5_7620 = addAndReturn(Setting.number("NametagScalePct", 100, 60, 180, 10));
        this.extOpt_0_4905 = addAndReturn(Setting.bool("ShowBackground", true));
        this.extOpt_1_1289 = addAndReturn(Setting.bool("ShowGamemode", false));
        this.extOpt_2_6177 = addAndReturn(Setting.bool("ShowEnchants", false));
        this.extOpt_3_5276 = addAndReturn(Setting.number("MaxTagDist", 64, 16, 256, 16));
        setVietnamese("Tên mục tiêu", "Tùy chỉnh chi tiết cho Tên mục tiêu (Nametags)");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    public int getMaxTagDistance() {
        Setting setting = getSetting("MaxTagDist");
        return setting == null ? 64 : Math.max(8, setting.getValue());
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
