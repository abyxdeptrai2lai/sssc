package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class PacketBypass extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("StrictOrder", true));
    private final Setting s1 = addAndReturn(Setting.number("MaxQueue", 32, 8, 128, 8));

    public PacketBypass() {
        super("PacketBypass", "PacketBypass (EXPLOIT)", Category.EXPLOIT);
        addSetting(Setting.bool("NoRotateSet", false));
        addSetting(Setting.bool("GroundSpoof", false));
        addSetting(Setting.bool("SwingNormalize", true));
        setVietnamese("Vượt kiểm gói tin", "Tùy chỉnh chi tiết cho Vượt kiểm gói tin (PacketBypass)");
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
