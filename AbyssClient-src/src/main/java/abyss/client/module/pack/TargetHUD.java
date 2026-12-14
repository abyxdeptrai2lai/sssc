package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class TargetHUD extends Module {
    private static TargetHUD instance;
    private final Setting s0 = addAndReturn(Setting.bool("ShowArmor", true));
    private final Setting s1 = addAndReturn(Setting.bool("ShowHealthBar", true));
    private final Setting showDistanceSetting = addAndReturn(Setting.bool("ShowDistance", true));
    private final Setting hudPosX = addAndReturn(Setting.number("HudPosX", 120, 0, 800, 10));
    private final Setting hudPosY = addAndReturn(Setting.number("HudPosY", 120, 0, 500, 10));

    public TargetHUD() {
        super("TargetHUD", "TargetHUD (ESP)", Category.ESP);
        instance = this;
        addSetting(Setting.bool("ShowPops", true));
        setVietnamese("Bảng mục tiêu", "Hiển thị thông tin thực thể đang ngắm");
    }

    public static TargetHUD getInstance() { return instance; }
    public static boolean isActive() { return instance != null && instance.isEnabled(); }
    public int getHudX() { return hudPosX.getValue(); }
    public int getHudY() { return hudPosY.getValue(); }
    public boolean showArmor() { return s0.isEnabled(); }
    public boolean showHealthBar() { return s1.isEnabled(); }
    public boolean showDistance() { return showDistanceSetting.isEnabled(); }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        // HUD is rendered by InGameHudMixin.
    }
}
