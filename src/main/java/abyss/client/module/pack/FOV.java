package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

/** Configurable client field of view. */
public final class FOV extends Module {
    private final Setting fov = addAndReturn(Setting.number("FOV", 110, 30, 150, 1));
    private int previousFov;
    private boolean captured;

    public FOV() {
        super("FOV", "Sets the client field of view", Category.ESP);
        setVietnamese("Góc nhìn", "Điều chỉnh góc nhìn của người chơi");
    }

    private Setting addAndReturn(Setting setting) { addSetting(setting); return setting; }

    @Override
    protected void onEnable() {
        if (mc != null && mc.options != null) {
            previousFov = mc.options.getFov().getValue();
            captured = true;
        }
    }

    @Override
    public void onTick() {
        if (mc != null && mc.options != null) mc.options.getFov().setValue(fov.getValue());
    }

    @Override
    protected void onDisable() {
        if (captured && mc != null && mc.options != null) mc.options.getFov().setValue(previousFov);
        captured = false;
    }
}
