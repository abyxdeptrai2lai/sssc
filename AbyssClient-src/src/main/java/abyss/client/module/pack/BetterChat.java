package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class BetterChat extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("NoStackSpam", true));
    private final Setting s1 = addAndReturn(Setting.bool("Timestamps", true));

    public BetterChat() {
        super("BetterChat", "BetterChat (MISC)", Category.MISC);
        addSetting(Setting.bool("InfiniteHistory", true));
        addSetting(Setting.bool("AntiSpamStack", true));
        setVietnamese("Chat gọn đẹp", "Tùy chỉnh chi tiết cho Chat gọn đẹp (BetterChat)");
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
