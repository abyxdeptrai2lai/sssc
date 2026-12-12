package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class CameraClip extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("ClipF5", true));
    private final Setting s1 = addAndReturn(Setting.number("CamDistance", 4, 2, 10, 1));

    public CameraClip() {
        super("CameraClip", "CameraClip (ESP)", Category.ESP);
        addSetting(Setting.number("CameraDistance", 4, 2, 12, 1));
        addSetting(Setting.bool("IgnoreBlocks", true));
        setVietnamese("Camera xuyên tường", "Tùy chỉnh chi tiết cho Camera xuyên tường (CameraClip)");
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
