package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class TargetHUD extends Module {
    private static TargetHUD instance;
    private final Setting s0 = addAndReturn(Setting.bool("ShowArmor", true));
    private final Setting s1 = addAndReturn(Setting.bool("ShowHealthBar", true));

    public TargetHUD() {
        super("TargetHUD", "TargetHUD (ESP)", Category.ESP);
        instance = this;
        addSetting(Setting.bool("ShowPops", true));
        addSetting(Setting.bool("ShowDistance", true));
        addSetting(Setting.number("HudPosX", 120, 0, 800, 10));
        addSetting(Setting.number("HudPosY", 120, 0, 500, 10));
        setVietnamese("Bảng mục tiêu", "Tùy chỉnh chi tiết cho Bảng mục tiêu (TargetHUD)");
    }

    public static TargetHUD getInstance() { return instance; }

    public static boolean isActive() {
        return instance != null && instance.isEnabled();
    }

    public int getHudX() { return getSetting("HudPosX").getValue(); }
    public int getHudY() { return getSetting("HudPosY").getValue(); }
    public boolean showHealthBar() { return getSetting("ShowHealthBar").isEnabled(); }
    public boolean showDistance() { return getSetting("ShowDistance").isEnabled(); }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
