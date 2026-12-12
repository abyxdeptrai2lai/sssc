package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Blink extends Module {
    private final Setting s0 = addAndReturn(Setting.number("MaxHoldTicks", 40, 5, 200, 5));
    private final Setting s1 = addAndReturn(Setting.bool("AutoFlush", true));

    public Blink() {
        super("Blink", "Blink (EXPLOIT)", Category.EXPLOIT);
        addSetting(Setting.bool("ShowDummyPlayer", true));
        addSetting(Setting.bool("AutoPulse", false));
        addSetting(Setting.number("PulsePackets", 20, 5, 100, 5));
        setVietnamese("Giữ gói tin tạm thời", "Tùy chỉnh chi tiết cho Giữ gói tin tạm thời (Blink)");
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
