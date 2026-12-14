package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class HitboxExpand extends Module {
    private final Setting s0 = addAndReturn(Setting.number("ExpandSize", 2, 1, 10, 1));
    private final Setting s1 = addAndReturn(Setting.bool("PlayersOnly", true));

    public HitboxExpand() {
        super("HitboxExpand", "HitboxExpand (PVP)", Category.PVP);
        addSetting(Setting.number("ExpandAmountPct", 20, 0, 100, 5));
        addSetting(Setting.bool("IgnoreInvisibles", true));
        setVietnamese("Mở rộng Hitbox", "Tùy chỉnh chi tiết cho Mở rộng Hitbox (HitboxExpand)");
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
