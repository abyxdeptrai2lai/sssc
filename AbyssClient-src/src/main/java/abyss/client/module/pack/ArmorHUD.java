package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class ArmorHUD extends Module {
    private static ArmorHUD instance;
    private final Setting s0 = addAndReturn(Setting.bool("ShowDurability", true));
    private final Setting s1 = addAndReturn(Setting.mode("Orientation", java.util.List.of("Horizontal", "Vertical"), 0));

    public ArmorHUD() {
        super("ArmorHUD", "ArmorHUD (ESP)", Category.ESP);
        instance = this;
        addSetting(Setting.bool("ShowDurabilityPct", true));
        addSetting(Setting.bool("HorizontalLayout", true));
        addSetting(Setting.bool("WarnLowDurability", true));
        setVietnamese("Bảng giáp", "Tùy chỉnh chi tiết cho Bảng giáp (ArmorHUD)");
    }

    public static ArmorHUD getInstance() { return instance; }

    public static boolean isActive() {
        return instance != null && instance.isEnabled();
    }

    public boolean showDurability() { return getSetting("ShowDurability").isEnabled(); }
    public boolean verticalLayout() { return "Vertical".equals(getSetting("Orientation").getMode()); }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
