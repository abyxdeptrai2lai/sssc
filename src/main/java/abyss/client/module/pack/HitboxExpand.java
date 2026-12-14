package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public class HitboxExpand extends Module {
    private static HitboxExpand instance;

    public static float getExpansionFor(Entity target) {
        HitboxExpand module = instance;
        if (module == null || !module.isEnabled() || target == null || target == mc.player) return 0.0f;
        if (module.s1.isEnabled() && !(target instanceof PlayerEntity)) return 0.0f;
        Setting ignoreInvisible = module.getSetting("IgnoreInvisibles");
        if (ignoreInvisible != null && ignoreInvisible.isEnabled() && target.isInvisible()) return 0.0f;
        double size = module.s0.getDoubleValue();
        Setting amount = module.getSetting("ExpandAmountPct");
        double pct = amount == null ? 20.0 : amount.getDoubleValue();
        return (float)Math.max(0.0, Math.min(8.0, size * pct / 100.0));
    }
    private final Setting s0 = addAndReturn(Setting.number("ExpandSize", 2, 1, 10, 1));
    private final Setting s1 = addAndReturn(Setting.bool("PlayersOnly", true));

    public HitboxExpand() {
        super("HitboxExpand", "HitboxExpand (PVP)", Category.PVP);
        instance = this;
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
