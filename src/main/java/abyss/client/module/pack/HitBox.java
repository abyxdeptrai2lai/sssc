package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;

public final class HitBox extends Module {
    private final Setting xz = addAndReturn(Setting.number("XZExpand", 0.3, 0, 2, 0.1));
    private final Setting y = addAndReturn(Setting.number("YExpand", 0, 0, 2, 0.1));

    public HitBox() {
        super("HitBox", "Adjusts client-side living entity bounding boxes", Category.PVP);
        setVietnamese("HitBox", "Điều chỉnh vùng va chạm hiển thị phía máy khách");
    }

    private Setting addAndReturn(Setting setting) { addSetting(setting); return setting; }

    public static Box expand(Entity entity, Box original) {
        HitBox module = getInstance();
        if (module == null || !module.isEnabled() || !(entity instanceof LivingEntity) || entity == mc.player) return original;
        return original.expand(module.xz.getValue(), module.y.getValue(), module.xz.getValue());
    }

    private static HitBox getInstance() {
        for (var module : abyss.client.module.ModuleManager.getInstance().getModules()) {
            if (module instanceof HitBox hitBox) return hitBox;
        }
        return null;
    }
}
