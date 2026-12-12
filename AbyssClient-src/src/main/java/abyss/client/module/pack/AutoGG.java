package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoGG extends Module {
    private final Setting s0 = addAndReturn(Setting.number("SendDelaySec", 1, 0, 10, 1));
    private final Setting s1 = addAndReturn(Setting.bool("OnlyWin", false));

    public AutoGG() {
        super("AutoGG", "AutoGG (MISC)", Category.MISC);
        addSetting(Setting.number("DelayTicks", 10, 0, 60, 5));
        addSetting(Setting.bool("OnWinOnly", true));
        setVietnamese("Tự chào GG", "Tùy chỉnh chi tiết cho Tự chào GG (AutoGG)");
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
