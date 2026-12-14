package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class HealthTags extends Module {
    private final Setting showHearts = addAndReturn(Setting.bool("ShowHearts", true));
    private final Setting showAbsorption = addAndReturn(Setting.bool("ShowAbsorption", true));
    private final Setting maxDistance = addAndReturn(Setting.number("MaxDistance", 64, 8, 192, 8));

    public HealthTags() {
        super("HealthTags", "Displays health and absorption bars above living entities", Category.ESP);
        setVietnamese("Hiển thị máu", "Hiển thị thanh máu và máu hấp thụ của thực thể");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public boolean showHearts() { return showHearts.isEnabled(); }
    public boolean showAbsorption() { return showAbsorption.isEnabled(); }
    public int getMaxDistance() { return maxDistance.getValue(); }

    @Override
    public void onTick() {
        // Rendered with the other entity ESP overlays.
    }
}
