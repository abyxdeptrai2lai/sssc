package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class NoOverlay extends Module {
    private static NoOverlay instance;
    public static boolean isActive() { return instance != null && instance.isEnabled(); }
    public static boolean hideFire() { return isActive() && boolSetting("NoFireOverlay", true); }
    public static boolean hideWater() { return isActive() && boolSetting("NoWaterOverlay", true); }
    public static boolean hidePumpkin() { return isActive() && boolSetting("NoPumpkinOverlay", true); }
    public static boolean hideHurtCam() { return isActive() && boolSetting("NoHurtCam", true); }
    public static boolean hideTotemPopAnimation() {
        return isActive() && boolSetting("NoTotemPopAnim", false);
    }
    private static boolean boolSetting(String name, boolean fallback) {
        Setting setting = instance == null ? null : instance.getSetting(name);
        return setting == null ? fallback : setting.isEnabled();
    }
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

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (!isEnabled() || mc.player == null || mc.world == null) return;
        if (boolSetting("NoBlindness", true)) {
            mc.player.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.BLINDNESS);
        }
        if (boolSetting("NoNausea", true)) {
            mc.player.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.NAUSEA);
        }
    }
}
