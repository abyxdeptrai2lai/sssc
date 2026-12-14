package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class BoatFly extends Module {
    private final Setting s0 = addAndReturn(Setting.number("BoatSpeed", 2, 1, 10, 1));
    private final Setting s1 = addAndReturn(Setting.bool("VerticalLift", true));

    public BoatFly() {
        super("BoatFly", "BoatFly (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.number("BoatHorizSpeed", 3, 1, 15, 1));
        addSetting(Setting.number("BoatVertSpeed", 2, 1, 10, 1));
        addSetting(Setting.number("GlideFallSpeed", 1, 0, 5, 1));
        addSetting(Setting.bool("CancelGravity", true));
        addSetting(Setting.bool("AntiKickPacket", true));
        setVietnamese("Bay bằng thuyền", "Tùy chỉnh chi tiết cho Bay bằng thuyền (BoatFly)");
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
