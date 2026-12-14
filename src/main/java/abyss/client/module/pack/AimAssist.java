package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AimAssist extends Module {
    private final Setting s0 = addAndReturn(Setting.number("YawSpeed", 25, 5, 100, 5));
    private final Setting s1 = addAndReturn(Setting.number("PitchSpeed", 20, 5, 100, 5));
    private final Setting s2 = addAndReturn(Setting.number("AimFov", 90, 15, 180, 15));

    public AimAssist() {
        super("AimAssist", "AimAssist (PVP)", Category.PVP);
        addSetting(Setting.mode("AimPart", java.util.List.of("Chest", "Head", "Eyes", "Closest"), 0));
        addSetting(Setting.number("HorizontalAimSpeed", 6, 1, 25, 1));
        addSetting(Setting.number("VerticalAimSpeed", 4, 1, 25, 1));
        addSetting(Setting.bool("RequireWeapon", true));
        addSetting(Setting.bool("ClickAimOnly", false));
        addSetting(Setting.bool("CheckLineOfSight", true));
        setVietnamese("Hỗ trợ ngắm", "Tùy chỉnh chi tiết cho Hỗ trợ ngắm (AimAssist)");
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
