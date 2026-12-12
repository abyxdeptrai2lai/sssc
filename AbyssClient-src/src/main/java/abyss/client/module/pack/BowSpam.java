package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class BowSpam extends Module {
    private final Setting s0 = addAndReturn(Setting.number("ReleaseTicks", 3, 1, 15, 1));
    private final Setting s1 = addAndReturn(Setting.bool("AutoSwitch", false));

    public BowSpam() {
        super("BowSpam", "BowSpam (PVP)", Category.PVP);
        addSetting(Setting.bool("OnlyWhenMoving", false));
        addSetting(Setting.bool("RequireTarget", false));
        setVietnamese("Bắn cung liên tục", "Tùy chỉnh chi tiết cho Bắn cung liên tục (BowSpam)");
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
