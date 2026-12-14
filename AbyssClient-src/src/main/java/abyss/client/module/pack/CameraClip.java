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
        return instance != null && instance.isEnabled();
    }

    public static CameraClip getInstance() { return instance; }
    public boolean isClipF5Enabled() { return clipF5.isEnabled(); }
    public boolean shouldIgnoreBlocks() { return getSetting("IgnoreBlocks").isEnabled(); }
    public float getCameraDistance() { return camDistance.getValue(); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}