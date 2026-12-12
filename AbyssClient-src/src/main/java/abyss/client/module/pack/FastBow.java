package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class FastBow extends Module {
    private final Setting s0 = addAndReturn(Setting.number("ChargeBoost", 2, 1, 5, 1));

    public FastBow() {
        super("FastBow", "FastBow (PVP)", Category.PVP);
        addSetting(Setting.number("PacketMultiplier", 20, 5, 40, 5));
        addSetting(Setting.bool("OnlyOnGround", true));
        setVietnamese("Bắn cung nhanh", "Tùy chỉnh chi tiết cho Bắn cung nhanh (FastBow)");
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
