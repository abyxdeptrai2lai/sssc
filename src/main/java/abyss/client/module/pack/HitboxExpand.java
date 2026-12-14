package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public class HitboxExpand extends Module {
    private static HitboxExpand instance;
    public static float getExpansionFor(Entity target) {
        HitboxExpand module = instance;
        MinecraftClient client = MinecraftClient.getInstance();
        if (module == null || !module.isEnabled() || target == null
                || client == null || client.player == null || target == client.player) return 0.0f;
        if (module.s1.isEnabled() && !(target instanceof PlayerEntity)) return 0.0f;
        if (module.s3.isEnabled() && target.isInvisible()) return 0.0f;
        double size = module.s0.getDoubleValue();
        double pct = module.s2.getDoubleValue();
        return (float)Math.max(0.0, Math.min(16.0, size * pct / 100.0));
    }
    private final Setting s0 = addAndReturn(Setting.number("ExpandSize", 2.0, 0.1, 16.0, 0.1));
    private final Setting s1 = addAndReturn(Setting.bool("PlayersOnly", true));
    private final Setting s2 = addAndReturn(Setting.number("ExpandAmountPct", 20, 0, 300, 5));
    private final Setting s3 = addAndReturn(Setting.bool("IgnoreInvisibles", true));

    public HitboxExpand() {
        super("HitboxExpand", "HitboxExpand (PVP)", Category.PVP);
        instance = this;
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
