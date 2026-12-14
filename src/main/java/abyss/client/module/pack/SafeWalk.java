package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class SafeWalk extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("SneakAtEdge", false));
    private final Setting s1 = addAndReturn(Setting.bool("BridgeOnly", false));

    public SafeWalk() {
        super("SafeWalk", "SafeWalk (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.bool("EdgeSneak", false));
        addSetting(Setting.bool("OnlyWithBlocks", false));
        addSetting(Setting.number("EdgeMarginPct", 30, 5, 50, 5));
        setVietnamese("Giữ mép an toàn", "Tùy chỉnh chi tiết cho Giữ mép an toàn (SafeWalk)");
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
