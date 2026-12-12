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
        setVietnamese("Danh sách bật", "Tùy chỉnh chi tiết cho Danh sách bật (ArrayListHUD)");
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
