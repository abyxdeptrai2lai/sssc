package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

/**
 * Separate FOV variant ported from the imported source.
 * It does not replace or modify the existing Zoom module.
 */
public final class FOVV2 extends Module {
    private static FOVV2 instance;
    private final Setting fovSetting;

    public FOVV2() {
        super("FOV V2", "Adjusts the game field of view while enabled.", Category.MISC);
        instance = this;
        fovSetting = Setting.number("FOV", 120, 30, 170, 1);
        addSetting(fovSetting);
    }

    public static FOVV2 getInstance() {
        return instance;
    }

    public void setFov(double fov) {
        fovSetting.setValue((int) Math.max(30, Math.min(170, Math.round(fov))));
    }

    public double getFov() {
        return fovSetting.getValue();
    }
}
