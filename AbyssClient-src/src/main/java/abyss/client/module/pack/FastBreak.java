package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;

public class FastBreak extends Module {
    private final Setting breakSpeed = addAndReturn(Setting.number("BreakSpeed%", 120, 100, 250, 10));
    private final Setting breakType = addAndReturn(Setting.mode("BreakType", java.util.List.of("SpeedMine", "PacketMine", "Instant"), 0));
    private final Setting speedMultiplier = addAndReturn(Setting.number("SpeedMultiplierPct", 135, 100, 250, 5));
    private final Setting removeCooldown = addAndReturn(Setting.bool("RemoveBreakCooldown", true));
    private final Setting crystalSupport = addAndReturn(Setting.bool("CrystalSupport", true));

    public FastBreak() {
        super("FastBreak", "FastBreak (SURVIVAL)", Category.SURVIVAL);
        setVietnamese("Phá block nhanh", "Tăng tốc độ đào block");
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

        String mode = fastBreak.breakType.getMode();
        if ("Instant".equalsIgnoreCase(mode) || "PacketMine".equalsIgnoreCase(mode)) return 1.0f;

        float multiplier = fastBreak.speedMultiplier.getValue() / 100.0f;
        if (fastBreak.breakSpeed.getValue() > 100) {
            multiplier = Math.max(multiplier, fastBreak.breakSpeed.getValue() / 100.0f);
        }
        return Math.min(1.0f, vanillaDelta * Math.max(1.0f, multiplier));
    }

    @Override
    public void onTick() {
        // Mining speed is applied by the BlockState and interaction-manager mixins.
    }
}
