package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class DupeCheck extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("ScanInventory", true));
    private final Setting s1 = addAndReturn(Setting.bool("WarnDuplicate", true));

    public DupeCheck() {
        super("DupeCheck", "DupeCheck (EXPLOIT)", Category.EXPLOIT);
        addSetting(Setting.bool("ScanShulkers", true));
        addSetting(Setting.bool("ChatAlert", true));
        setVietnamese("Kiểm tra trùng đồ", "Tùy chỉnh chi tiết cho Kiểm tra trùng đồ (DupeCheck)");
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
