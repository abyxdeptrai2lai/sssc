package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;

public class TimeChanger extends Module {
    private static TimeChanger instance;

    private final Setting customTimeSetting = addAndReturn(Setting.number("CustomTime", 6000, 0, 24000, 1000));
    private final Setting timePresetSetting = addAndReturn(Setting.mode("TimePreset", List.of("Day", "Noon", "Sunset", "Night", "Custom"), 0));

    public TimeChanger() {
        super("TimeChanger", "Changes the displayed time locally without changing server time", Category.ESP);
        setVietnamese("Đổi giờ cá nhân", "Thay đổi giờ hiển thị ở máy của bạn, không đổi giờ máy chủ");
        instance = this;
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public static TimeChanger getInstance() {
        return instance;
    }

    public long getClientTime() {
        return switch (timePresetSetting.getMode()) {
            case "Day" -> 1000L;
            case "Noon" -> 6000L;
            case "Sunset" -> 12000L;
            case "Night" -> 18000L;
            default -> customTimeSetting.getValue();
        };
    }

    @Override
    public void onTick() {
        // The world-time mixin reads this module's selected local time.
    }
}
