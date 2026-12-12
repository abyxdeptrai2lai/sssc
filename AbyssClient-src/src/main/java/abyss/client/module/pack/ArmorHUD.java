package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class ArmorHUD extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("ShowDurability", true));
    private final Setting s1 = addAndReturn(Setting.mode("Orientation", java.util.List.of("Horizontal", "Vertical"), 0));

    public ArmorHUD() {
        super("ArmorHUD", "ArmorHUD (ESP)", Category.ESP);
        addSetting(Setting.bool("ShowDurabilityPct", true));
        addSetting(Setting.bool("HorizontalLayout", true));
        addSetting(Setting.bool("WarnLowDurability", true));
        setVietnamese("Bảng giáp", "Tùy chỉnh chi tiết cho Bảng giáp (ArmorHUD)");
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
