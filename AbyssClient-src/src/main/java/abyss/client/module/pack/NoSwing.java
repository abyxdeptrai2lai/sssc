package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class NoSwing extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("ClientSwing", false));
    private final Setting s1 = addAndReturn(Setting.bool("ServerPacket", true));

    public NoSwing() {
        super("NoSwing", "NoSwing (EXPLOIT)", Category.EXPLOIT);
        addSetting(Setting.mode("SwingCancelMode", java.util.List.of("ServerOnly", "ClientAndServer"), 0));
        setVietnamese("Ẩn vung tay", "Tùy chỉnh chi tiết cho Ẩn vung tay (NoSwing)");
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
