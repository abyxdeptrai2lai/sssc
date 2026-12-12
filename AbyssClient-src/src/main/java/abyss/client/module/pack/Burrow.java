package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Burrow extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("UseObsidian", true));
    private final Setting s1 = addAndReturn(Setting.bool("CenterJump", true));

    public Burrow() {
        super("Burrow", "Burrow (PVP)", Category.PVP);
        addSetting(Setting.mode("BlockChoice", java.util.List.of("Obsidian", "EnderChest", "Anvil"), 0));
        addSetting(Setting.number("RubberbandOffset", 3, 1, 7, 1));
        addSetting(Setting.bool("AutoCenter", true));
        addSetting(Setting.bool("RotateDown", true));
        setVietnamese("Chui block chân", "Tùy chỉnh chi tiết cho Chui block chân (Burrow)");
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
