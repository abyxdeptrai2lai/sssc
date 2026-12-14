package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Spammer extends Module {
    private final Setting s0 = addAndReturn(Setting.number("DelaySec", 5, 1, 120, 1));
    private final Setting s1 = addAndReturn(Setting.bool("RandomSuffix", true));

        private final Setting modCustomOpt_0_9487;
    private final Setting modCustomOpt_1_8236;
    private final Setting modCustomOpt_2_4271;
    private final Setting modCustomOpt_3_2800;
public Spammer() {
        super("Spammer", "Spammer (MISC)", Category.MISC);
        addSetting(Setting.bool("IgnoreGui", false));
        this.modCustomOpt_0_9487 = addAndReturn(Setting.bool("AddRandomTag", true));
        this.modCustomOpt_1_8236 = addAndReturn(Setting.bool("SkipIfChatClosed", false));
        this.modCustomOpt_2_4271 = addAndReturn(Setting.number("SpamIntervalSec", 6, 1, 120, 1));
        this.modCustomOpt_3_2800 = addAndReturn(Setting.number("SpamMaxCount", 50, 1, 500, 5));
        setVietnamese("Tự gửi tin nhắn", "Tùy chỉnh chi tiết cho Tự gửi tin nhắn (Spammer)");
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
