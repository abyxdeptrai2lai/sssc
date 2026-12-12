package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class GhostHand extends Module {
    private final Setting s0 = addAndReturn(Setting.number("ReachBlock", 4, 1, 6, 1));

    public GhostHand() {
        super("GhostHand", "GhostHand (EXPLOIT)", Category.EXPLOIT);
        addSetting(Setting.bool("ContainersOnly", true));
        addSetting(Setting.number("InteractReach", 5, 3, 7, 1));
        setVietnamese("Tương tác xuyên block", "Tùy chỉnh chi tiết cho Tương tác xuyên block (GhostHand)");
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
