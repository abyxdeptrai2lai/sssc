package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoRespawn extends Module {
    private final Setting s0 = addAndReturn(Setting.number("RespawnDelay", 2, 0, 20, 1));

    public AutoRespawn() {
        super("AutoRespawn", "AutoRespawn (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.number("RespawnDelayTicks", 5, 0, 60, 5));
        addSetting(Setting.bool("LogDeathCoords", true));
        addSetting(Setting.bool("SendHomeCommand", false));
        setVietnamese("Tự hồi sinh", "Tùy chỉnh chi tiết cho Tự hồi sinh (AutoRespawn)");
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
