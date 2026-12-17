package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

/** Separate V2 variant; the original HitboxExpand module remains untouched. */
public class HitboxExpandV2 extends Module {
    public HitboxExpandV2() {
        super("HitboxExpandV2", "Hitbox Expand V2", Category.PVP);
        addSetting(Setting.number("ExpandSizeV2", 2, 1, 10, 1));
        addSetting(Setting.bool("PlayersOnlyV2", true));
        addSetting(Setting.number("ExpandAmountPctV2", 20, 0, 100, 5));
        addSetting(Setting.bool("IgnoreInvisiblesV2", true));
        setVietnamese("Mở rộng Hitbox V2", "Bản V2 riêng của module HitboxExpand");
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
