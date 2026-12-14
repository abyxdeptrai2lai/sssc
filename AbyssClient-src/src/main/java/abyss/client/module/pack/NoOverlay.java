package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class NoOverlay extends Module {
    private static NoOverlay instance;
    private final Setting noFire = addAndReturn(Setting.bool("NoFireOverlay", true));
    private final Setting noWater = addAndReturn(Setting.bool("NoWaterOverlay", true));
    private final Setting noBlindness = addAndReturn(Setting.bool("NoBlindness", true));
    private final Setting noPumpkin = addAndReturn(Setting.bool("NoPumpkinOverlay", true));
    private final Setting noTotemPop = addAndReturn(Setting.bool("NoTotemPopAnim", false));
    private final Setting noHurtCam = addAndReturn(Setting.bool("NoHurtCam", true));
    private final Setting noNausea = addAndReturn(Setting.bool("NoNausea", true));

    public NoOverlay() {
        super("NoOverlay", "NoOverlay (ESP)", Category.ESP);
        instance = this;
        setVietnamese("Bỏ che màn hình", "Tắt riêng từng hiệu ứng che màn hình");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public static NoOverlay getInstance() { return instance; }
    public boolean hideFire() { return noFire.isEnabled(); }
    public boolean hideWater() { return noWater.isEnabled(); }
    public boolean hideBlindness() { return noBlindness.isEnabled(); }
    public boolean hidePumpkin() { return noPumpkin.isEnabled(); }
    public boolean hideTotemPop() { return noTotemPop.isEnabled(); }
    public boolean hideHurtCam() { return noHurtCam.isEnabled(); }
    public boolean hideNausea() { return noNausea.isEnabled(); }

    @Override
    public void onTick() {
        // Individual overlays are cancelled by their corresponding render hooks.
    }
}
