package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class HealthTags extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("ShowHearts", true));
    private final Setting s1 = addAndReturn(Setting.bool("ShowAbsorption", true));

    public HealthTags() {
        super("HealthTags", "HealthTags (ESP)", Category.ESP);
        setVietnamese("Hiển thị máu", "Tùy chỉnh chi tiết cho Hiển thị máu (HealthTags)");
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
