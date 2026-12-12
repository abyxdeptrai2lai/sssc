package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class InventoryCleaner extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("DropJunk", true));
    private final Setting s1 = addAndReturn(Setting.bool("KeepTools", true));

    public InventoryCleaner() {
        super("InventoryCleaner", "InventoryCleaner (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.number("CleanDelayTicks", 2, 0, 10, 1));
        addSetting(Setting.bool("DropDupedArmor", true));
        addSetting(Setting.bool("DropWeakerTools", true));
        addSetting(Setting.bool("KeepBlocks", true));
        addSetting(Setting.bool("KeepFood", true));
        addSetting(Setting.bool("OnlyInInventoryGui", true));
        setVietnamese("Dọn túi đồ", "Tùy chỉnh chi tiết cho Dọn túi đồ (InventoryCleaner)");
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
