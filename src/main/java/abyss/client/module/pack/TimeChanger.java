package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class TimeChanger extends Module {
    private static TimeChanger instance;
    public static boolean isActive() { return instance != null && instance.isEnabled(); }
    public static long getClientTime() {
        if (!isActive()) return 6000L;
        Setting preset = instance.getSetting("TimePreset");
        String mode = preset == null ? "Custom" : preset.getMode();
        return switch (mode) {
            case "Day" -> 1000L;
            case "Noon" -> 6000L;
            case "Sunset" -> 12000L;
            case "Night" -> 13000L;
            default -> {
                Setting custom = instance.getSetting("CustomTime");
                Setting worldTime = instance.getSetting("WorldTime");
                int value = worldTime == null ? 6000 : worldTime.getValue();
                if (value == 6000 && custom != null) value = custom.getValue();
                yield Math.max(0, Math.min(24000, value));
            }
        };
    }
    private final Setting s0 = addAndReturn(Setting.number("CustomTime", 6000, 0, 24000, 1000));
    private final Setting s1 = addAndReturn(Setting.mode("TimePreset", java.util.List.of("Custom", "Day", "Noon", "Sunset", "Night"), 0));

    public TimeChanger() {
        super("TimeChanger", "TimeChanger (ESP)", Category.ESP);
        instance = this;
        addSetting(Setting.number("WorldTime", 6000, 0, 24000, 1000));
        setVietnamese("Đổi giờ cá nhân", "Tùy chỉnh chi tiết cho Đổi giờ cá nhân (TimeChanger)");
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
