package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class TotemPopCount extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("ShowChat", true));
    private final Setting s1 = addAndReturn(Setting.bool("ResetOnDeath", true));

    public TotemPopCount() {
        super("TotemPopCount", "TotemPopCount (PVP)", Category.PVP);
        addSetting(Setting.bool("AnnounceInChat", true));
        addSetting(Setting.bool("IncludeSelf", true));
        setVietnamese("Đếm vỡ Totem", "Tùy chỉnh chi tiết cho Đếm vỡ Totem (TotemPopCount)");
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
