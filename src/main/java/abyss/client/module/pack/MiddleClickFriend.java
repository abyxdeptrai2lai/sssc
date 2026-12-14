package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class MiddleClickFriend extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("NotifyChat", true));
    private final Setting s1 = addAndReturn(Setting.bool("IgnoreDamage", true));

    public MiddleClickFriend() {
        super("MiddleClickFriend", "MiddleClickFriend (MISC)", Category.MISC);
        addSetting(Setting.bool("NotifyInChat", true));
        setVietnamese("Chuột giữa kết bạn", "Tùy chỉnh chi tiết cho Chuột giữa kết bạn (MiddleClickFriend)");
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
