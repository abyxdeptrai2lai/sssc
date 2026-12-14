package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class ItemESP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("ItemRange", 48, 8, 128, 8));
    private final Setting s1 = addAndReturn(Setting.bool("ShowCount", true));

    public ItemESP() {
        super("ItemESP", "ItemESP (ESP)", Category.ESP);
        addSetting(Setting.bool("ShowItemNames", true));
        addSetting(Setting.bool("ShowStackCount", true));
        addSetting(Setting.bool("OnlyValuables", false));
        addSetting(Setting.number("MaxItemDist", 48, 8, 128, 8));
        setVietnamese("ESP vật phẩm rơi", "Tùy chỉnh chi tiết cho ESP vật phẩm rơi (ItemESP)");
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
