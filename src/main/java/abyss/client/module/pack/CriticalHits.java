package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class CriticalHits extends Module {
    private final Setting s0 = addAndReturn(Setting.mode("CritMode", java.util.List.of("Jump", "MiniHop", "Packet"), 0));
    private final Setting s1 = addAndReturn(Setting.bool("WeaponOnly", true));

    public CriticalHits() {
        super("CriticalHits", "CriticalHits (PVP)", Category.PVP);
        addSetting(Setting.bool("PauseOnLiquid", true));
        addSetting(Setting.bool("PauseOnLadder", true));
        addSetting(Setting.bool("OnlyWithSword", false));
        setVietnamese("Đánh chí mạng", "Tùy chỉnh chi tiết cho Đánh chí mạng (CriticalHits)");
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
