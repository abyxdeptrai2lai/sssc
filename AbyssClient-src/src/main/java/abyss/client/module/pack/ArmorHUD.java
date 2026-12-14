package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class ArmorHUD extends Module {
    private static ArmorHUD instance;
    private final Setting s0 = addAndReturn(Setting.bool("ShowDurability", true));
    private final Setting s1 = addAndReturn(Setting.mode("Orientation", java.util.List.of("Horizontal", "Vertical"), 0));
    private final Setting showDurabilityPct = addAndReturn(Setting.bool("ShowDurabilityPct", true));
    private final Setting horizontalLayout = addAndReturn(Setting.bool("HorizontalLayout", true));
    private final Setting warnLowDurability = addAndReturn(Setting.bool("WarnLowDurability", true));

    public ArmorHUD() {
        super("ArmorHUD", "ArmorHUD (ESP)", Category.ESP);
        instance = this;
        setVietnamese("Bảng giáp", "Hiển thị giáp đang mặc và độ bền");
    }

    public static ArmorHUD getInstance() { return instance; }
    public static boolean isActive() { return instance != null && instance.isEnabled(); }

    public boolean showDurability() { return s0.isEnabled() && showDurabilityPct.isEnabled(); }
    public boolean verticalLayout() { return "Vertical".equals(s1.getMode()) || !horizontalLayout.isEnabled(); }
    public boolean warnLowDurability() { return warnLowDurability.isEnabled(); }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        // HUD is rendered by InGameHudMixin.
    }
}
