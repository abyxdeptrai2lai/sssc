package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class PlayerESP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("MaxRange", 64, 16, 256, 16));
    private final Setting s1 = addAndReturn(Setting.bool("ShowBox", true));
    private final Setting s2 = addAndReturn(Setting.bool("ShowTracer", false));

        private final Setting extraSet0_4535 = addAndReturn(Setting.mode("BoxStyle", java.util.List.of("FullBox", "Corner", "2D"), 0));
    private final Setting extraSet1_6514 = addAndReturn(Setting.bool("ShowHealth", true));
    private final Setting extOpt_0_2354;
    private final Setting extOpt_1_3635;
    private final Setting extOpt_2_1544;
    private final Setting extOpt_3_5105;
    private final Setting modCustomOpt_0_2884;
    private final Setting modCustomOpt_1_1796;
    private final Setting modCustomOpt_2_1205;
    private final Setting modCustomOpt_3_2830;
    private final Setting modCustomOpt_4_8048;
public PlayerESP() {
        super("PlayerESP", "PlayerESP (ESP)", Category.ESP);
        addSetting(Setting.mode("RenderMode", java.util.List.of("Box", "Corner", "Both"), 0));
        addSetting(Setting.bool("Tracers", false));
        addSetting(Setting.bool("HealthBar", true));
        addSetting(Setting.bool("FriendsHighlight", true));
        addSetting(Setting.number("MaxDistance", 96, 16, 256, 16));
        this.modCustomOpt_0_2884 = addAndReturn(Setting.bool("PlayerBox3D", true));
        this.modCustomOpt_1_1796 = addAndReturn(Setting.bool("PlayerTracerLine", false));
        this.modCustomOpt_2_1205 = addAndReturn(Setting.bool("PlayerHealthBar", true));
        this.modCustomOpt_3_2830 = addAndReturn(Setting.bool("HighlightEnemyBlue", false));
        this.modCustomOpt_4_8048 = addAndReturn(Setting.number("PlayerEspMaxDist", 80, 16, 256, 16));
        this.extOpt_0_2354 = addAndReturn(Setting.bool("ShowNametagLine", true));
        this.extOpt_1_3635 = addAndReturn(Setting.bool("ShowSkeleton", false));
        this.extOpt_2_1544 = addAndReturn(Setting.bool("TeamColor", false));
        this.extOpt_3_5105 = addAndReturn(Setting.number("LineWidth", 1, 1, 5, 1));
        setVietnamese("ESP người chơi", "Tùy chỉnh chi tiết cho ESP người chơi (PlayerESP)");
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
