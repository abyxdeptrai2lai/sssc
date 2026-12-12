package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class BlockESP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("BlockScan", 32, 8, 96, 8));
    private final Setting s1 = addAndReturn(Setting.bool("OreFilter", true));

    public BlockESP() {
        super("BlockESP", "BlockESP (ESP)", Category.ESP);
        addSetting(Setting.bool("AncientDebris", true));
        addSetting(Setting.bool("DiamondOre", true));
        addSetting(Setting.bool("EmeraldOre", true));
        addSetting(Setting.bool("SpawnerBlock", true));
        addSetting(Setting.bool("PortalBlock", false));
        addSetting(Setting.number("SearchRange", 32, 8, 64, 8));
        setVietnamese("ESP block chọn", "Tùy chỉnh chi tiết cho ESP block chọn (BlockESP)");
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
