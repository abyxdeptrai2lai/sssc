package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class ShulkerESP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("ShulkerRange", 48, 8, 128, 8));
    private final Setting s1 = addAndReturn(Setting.bool("ShowContents", true));

    public ShulkerESP() {
        super("ShulkerESP", "ShulkerESP (ESP)", Category.ESP);
        addSetting(Setting.bool("ColorByDye", true));
        addSetting(Setting.bool("TracersToShulker", false));
        addSetting(Setting.number("MaxShulkerDist", 96, 16, 192, 16));
        setVietnamese("ESP hộp Shulker", "Tùy chỉnh chi tiết cho ESP hộp Shulker (ShulkerESP)");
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
