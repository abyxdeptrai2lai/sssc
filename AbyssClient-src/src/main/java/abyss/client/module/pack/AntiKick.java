package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class AntiKick extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("FilterPackets", true));
    private final Setting s1 = addAndReturn(Setting.bool("AutoNotify", true));

    public AntiKick() {
        super("AntiKick", "AntiKick (EXPLOIT)", Category.EXPLOIT);
        addSetting(Setting.bool("PreventFlyKick", true));
        addSetting(Setting.bool("PreventPacketSpam", true));
        setVietnamese("Chống văng kết nối", "Tùy chỉnh chi tiết cho Chống văng kết nối (AntiKick)");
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
