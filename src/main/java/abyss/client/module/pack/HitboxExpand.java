package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class HitboxExpand extends Module {
    private final Setting expandSize = addAndReturn(Setting.number("ExpandSize", 2.0, 0.1, 16.0, 0.1));
    private final Setting playersOnly = addAndReturn(Setting.bool("PlayersOnly", true));
    private final Setting expandAmount = addAndReturn(Setting.number("ExpandAmountPct", 100.0, 0.0, 300.0, 5.0));
    private final Setting ignoreInvisibles = addAndReturn(Setting.bool("IgnoreInvisibles", true));

    public HitboxExpand() {
        super("HitboxExpand", "Increase entity targeting margin without changing collision boxes", Category.PVP);
        setVietnamese("Mở rộng Hitbox", "Mở rộng vùng ngắm mục tiêu; giới hạn tối đa đã tăng");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public static float getExpansionFor(Entity target) {
        HitboxExpand module = null;
        for (Module candidate : ModuleManager.getInstance().getModules()) {
            if (candidate instanceof HitboxExpand hitbox && hitbox.isEnabled()) {
                module = hitbox;
                break;
            }
        }
        if (module == null || target == null || target == mc.player || !target.isAlive()) return 0.0f;
        if (module.playersOnly.isEnabled() && !(target instanceof PlayerEntity)) return 0.0f;
        if (!module.playersOnly.isEnabled() && !(target instanceof LivingEntity)) return 0.0f;
        if (module.ignoreInvisibles.isEnabled() && target.isInvisible()) return 0.0f;
        double amount = module.expandSize.getDoubleValue() * module.expandAmount.getDoubleValue() / 100.0;
        return (float)Math.max(0.0, Math.min(48.0, amount));
    }
}
