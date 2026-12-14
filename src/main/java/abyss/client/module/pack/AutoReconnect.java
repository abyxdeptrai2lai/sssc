package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoReconnect extends Module {
    private final Setting s0 = addAndReturn(Setting.number("RetrySec", 5, 1, 60, 1));
    private final Setting s1 = addAndReturn(Setting.bool("AutoJoin", true));

    public AutoReconnect() {
        super("AutoReconnect", "AutoReconnect (MISC)", Category.MISC);
        addSetting(Setting.number("ReconnectDelaySec", 5, 1, 60, 1));
        setVietnamese("Tự kết nối lại", "Tùy chỉnh chi tiết cho Tự kết nối lại (AutoReconnect)");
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
