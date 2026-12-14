package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class SoundFilter extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("MuteThunder", true));
    private final Setting s1 = addAndReturn(Setting.bool("MutePortals", false));

    public SoundFilter() {
        super("SoundFilter", "SoundFilter (MISC)", Category.MISC);
        addSetting(Setting.bool("MuteExplosions", false));
        addSetting(Setting.bool("MuteWither", true));
        addSetting(Setting.bool("MuteEnderman", true));
        setVietnamese("Lọc âm thanh", "Tùy chỉnh chi tiết cho Lọc âm thanh (SoundFilter)");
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
