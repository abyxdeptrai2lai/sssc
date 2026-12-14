package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;

public class FastPlace extends Module {
    private final Setting s0 = addAndReturn(Setting.number("PlaceInterval", 0, 0, 5, 1));
    private final Setting s1 = addAndReturn(Setting.bool("BlocksOnly", true));

    public FastPlace() {
        super("FastPlace", "FastPlace (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.number("PlaceTickDelay", 0, 0, 4, 1));
        addSetting(Setting.bool("IncludeCrystals", true));
        addSetting(Setting.bool("IncludeXP", true));
        setVietnamese("Đặt block nhanh", "Tùy chỉnh chi tiết cho Đặt block nhanh (FastPlace)");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    public static boolean isActive() {
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module instanceof FastPlace fastPlace && fastPlace.isEnabled()) return true;
        }
        return false;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
