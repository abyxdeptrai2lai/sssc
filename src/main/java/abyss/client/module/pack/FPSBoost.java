package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class FPSBoost extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("FastRenderHint", true));
    private final Setting s1 = addAndReturn(Setting.bool("LimitParticles", true));

    public FPSBoost() {
        super("FPSBoost", "FPSBoost (MISC)", Category.MISC);
        addSetting(Setting.bool("ReduceParticles", true));
        addSetting(Setting.bool("DisableEntityShadows", true));
        addSetting(Setting.bool("FastMathCache", true));
        setVietnamese("Tối ưu FPS", "Tùy chỉnh chi tiết cho Tối ưu FPS (FPSBoost)");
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
