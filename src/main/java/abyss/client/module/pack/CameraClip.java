package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class CameraClip extends Module {
    private static CameraClip instance;
    private final Setting clipF5 = addAndReturn(Setting.bool("ClipF5", true));
    private final Setting camDistance = addAndReturn(Setting.number("CamDistance", 4, 2, 10, 1));

    public CameraClip() {
        super("CameraClip", "CameraClip (ESP)", Category.ESP);
        instance = this;
        addSetting(Setting.number("CameraDistance", 4, 2, 12, 1));
        addSetting(Setting.bool("IgnoreBlocks", true));
        setVietnamese("Camera xuyên tường", "Tùy chỉnh chi tiết cho Camera xuyên tường (CameraClip)");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    public static boolean isActive() {
        return instance != null && instance.isEnabled()
            && instance.clipF5.isEnabled() && instance.ignoreBlocks();
    }

    public static float getCameraDistance(float fallback) {
        if (instance == null) return fallback;
        double legacy = instance.camDistance.getDoubleValue();
        Setting alias = instance.getSetting("CameraDistance");
        double value = legacy != 4.0 || alias == null ? legacy : alias.getDoubleValue();
        return (float)Math.max(2.0, Math.min(12.0, value));
    }

    private boolean ignoreBlocks() {
        Setting setting = getSetting("IgnoreBlocks");
        return setting == null || setting.isEnabled();
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}