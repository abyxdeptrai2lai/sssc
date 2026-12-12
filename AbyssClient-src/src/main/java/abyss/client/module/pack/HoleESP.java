package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class HoleESP extends Module {
    private final Setting s0 = addAndReturn(Setting.number("HoleScan", 10, 4, 24, 2));
    private final Setting s1 = addAndReturn(Setting.bool("SafeOnly", true));

    public HoleESP() {
        super("HoleESP", "HoleESP (ESP)", Category.ESP);
        addSetting(Setting.bool("BedrockHoles", true));
        addSetting(Setting.bool("ObsidianHoles", true));
        addSetting(Setting.bool("MixedHoles", true));
        addSetting(Setting.bool("DoubleHoles", true));
        addSetting(Setting.number("HoleRange", 12, 4, 24, 2));
        setVietnamese("ESP hố an toàn", "Tùy chỉnh chi tiết cho ESP hố an toàn (HoleESP)");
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
