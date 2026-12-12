package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoLog extends Module {
    private final Setting s0 = addAndReturn(Setting.number("LogHealth", 4, 1, 14, 1));
    private final Setting s1 = addAndReturn(Setting.bool("OnLowTotem", false));

    public AutoLog() {
        super("AutoLog", "AutoLog (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.number("DisconnectHealth", 6, 1, 19, 1));
        addSetting(Setting.bool("LogOnNoTotems", true));
        addSetting(Setting.bool("LogOnEnemyNear", false));
        addSetting(Setting.number("EnemyRadius", 16, 4, 64, 4));
        addSetting(Setting.bool("AutoDisableAfterLog", true));
        setVietnamese("Tự thoát khi nguy cấp", "Tùy chỉnh chi tiết cho Tự thoát khi nguy cấp (AutoLog)");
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
