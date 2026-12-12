package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class FastBreak extends Module {
    private final Setting s0 = addAndReturn(Setting.number("BreakSpeed%", 120, 100, 250, 10));

    public FastBreak() {
        super("FastBreak", "FastBreak (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.mode("BreakType", java.util.List.of("SpeedMine", "PacketMine", "Instant"), 0));
        addSetting(Setting.number("SpeedMultiplierPct", 135, 100, 250, 5));
        addSetting(Setting.bool("RemoveBreakCooldown", true));
        addSetting(Setting.bool("CrystalSupport", true));
        setVietnamese("Phá block nhanh", "Tùy chỉnh chi tiết cho Phá block nhanh (FastBreak)");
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
