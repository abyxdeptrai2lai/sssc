package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class ArrayListHUD extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("SortByLength", true));
    private final Setting s1 = addAndReturn(Setting.bool("ShowCategory", false));

    public ArrayListHUD() {
        super("ArrayListHUD", "ArrayListHUD (ESP)", Category.ESP);
        addSetting(Setting.mode("SortOrder", java.util.List.of("Length", "Alphabetical"), 0));
        addSetting(Setting.bool("ShowKeybinds", true));
        addSetting(Setting.bool("ShowVietnamese", false));
        setVietnamese("Danh sách bật", "Hiển thị các module đang bật trên HUD");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    public boolean sortByLength() {
        Setting order = getSetting("SortOrder");
        if (order != null && "Alphabetical".equals(order.getMode())) return false;
        return s0.isEnabled();
    }

    public boolean showCategory() {
        return s1.isEnabled();
    }

    public boolean showKeybinds() {
        Setting setting = getSetting("ShowKeybinds");
        return setting != null && setting.isEnabled();
    }

    public boolean showVietnamese() {
        Setting setting = getSetting("ShowVietnamese");
        return setting != null && setting.isEnabled();
    }

    @Override
    public void onTick() {
        // Rendering is handled by AbyssRuntimeHooks.
    }
}
