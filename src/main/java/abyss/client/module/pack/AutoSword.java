package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AutoSword extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("PreferSharpness", true));
    private final Setting s1 = addAndReturn(Setting.bool("ReturnSlot", true));

    public AutoSword() {
        super("AutoSword", "AutoSword (PVP)", Category.PVP);
        addSetting(Setting.bool("PreferFireAspect", false));
        addSetting(Setting.bool("SwitchBackOnIdle", false));
        addSetting(Setting.bool("PlayersOnly", true));
        setVietnamese("Tự chọn kiếm", "Tùy chỉnh chi tiết cho Tự chọn kiếm (AutoSword)");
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
