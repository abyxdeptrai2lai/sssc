package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Jesus extends Module {
    private final Setting s0 = addAndReturn(Setting.mode("WaterMode", java.util.List.of("Solid", "Bounce"), 0));

    public Jesus() {
        super("Jesus", "Jesus (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.mode("JesusMode", java.util.List.of("Solid", "Dolphin", "Bounce"), 0));
        addSetting(Setting.bool("WorkOnLava", true));
        addSetting(Setting.bool("DipOnSneak", true));
        addSetting(Setting.bool("FireProtectCheck", true));
        setVietnamese("Đi trên mặt nước", "Tùy chỉnh chi tiết cho Đi trên mặt nước (Jesus)");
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
