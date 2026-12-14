package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class NoOverlay extends Module {
    private static NoOverlay instance;
    private final Setting s0 = addAndReturn(Setting.bool("NoFireOverlay", true));
    private final Setting s1 = addAndReturn(Setting.bool("NoWaterOverlay", true));
    private final Setting s2 = addAndReturn(Setting.bool("NoBlindness", true));

    public NoOverlay() {
        super("NoOverlay", "NoOverlay (ESP)", Category.ESP);
        instance = this;
        addSetting(Setting.bool("NoPumpkinOverlay", true));
        addSetting(Setting.bool("NoTotemPopAnim", false));
        addSetting(Setting.bool("NoHurtCam", true));
        addSetting(Setting.bool("NoNausea", true));
        setVietnamese("Bỏ che màn hình", "Tùy chỉnh chi tiết cho Bỏ che màn hình (NoOverlay)");
    }

    public static NoOverlay getInstance() { return instance; }

    public boolean shouldHideOverlays() {
        return getSetting("NoFireOverlay").isEnabled()
            || getSetting("NoWaterOverlay").isEnabled()
            || getSetting("NoBlindness").isEnabled()
            || getSetting("NoPumpkinOverlay").isEnabled();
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
