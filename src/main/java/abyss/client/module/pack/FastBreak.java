package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;

public class FastBreak extends Module {
    private final Setting breakType = addAndReturn(Setting.mode(
        "BreakMode", java.util.List.of("SpeedMine", "PacketMine", "Instant"), 0));
    private final Setting breakMultiplier = addAndReturn(Setting.number("BreakMultiplier", 1.0, 1.0, 3.0, 0.1));
    private final Setting removeCooldown = addAndReturn(Setting.bool("RemoveBreakCooldown", true));
    private final Setting crystalSupport = addAndReturn(Setting.bool("CrystalSupport", true));

    public FastBreak() {
        super("FastBreak", "FastBreak (SURVIVAL)", Category.SURVIVAL);
        setVietnamese("Phá block nhanh", "Thanh kéo tốc độ đào từ x1 đến x3");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    private static FastBreak activeModule() {
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module instanceof FastBreak fastBreak && fastBreak.isEnabled()) return fastBreak;
        }
        return null;
    }

    public static boolean shouldRemoveCooldown() {
        FastBreak fastBreak = activeModule();
        return fastBreak != null && fastBreak.removeCooldown.isEnabled();
    }

    public static float applyBreakSpeed(float vanillaDelta) {
        FastBreak fastBreak = activeModule();
        if (fastBreak == null || vanillaDelta <= 0.0f) return vanillaDelta;

        if ("Instant".equalsIgnoreCase(fastBreak.breakType.getMode())) return 1.0f;

        float multiplier = (float) fastBreak.breakMultiplier.getDoubleValue();
        return Math.min(1.0f, vanillaDelta * Math.max(1.0f, multiplier));
    }

    @Override
    public void onTick() {
        // The block-breaking mixins apply the selected multiplier to vanilla mining progress.
    }
}
