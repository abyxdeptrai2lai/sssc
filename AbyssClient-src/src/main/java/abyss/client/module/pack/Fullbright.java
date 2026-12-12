package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Fullbright extends Module {
    private final Setting brightModeSetting = addAndReturn(Setting.mode("BrightMode", List.of("Gamma", "NightVision", "Both"), 2));
    private final Setting gammaStrengthPctSetting = addAndReturn(Setting.number("GammaStrengthPct", 1000, 100, 1500, 100));

    public Fullbright() {
        super("Fullbright", "Makes dark caves and night clearly visible", Category.ESP);
        setVietnamese("Sáng toàn màn hình", "Soi sáng hang động và ban đêm rõ ràng");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null) return;
        String mode = brightModeSetting.formatValue();
        if ("NightVision".equalsIgnoreCase(mode) || "Both".equalsIgnoreCase(mode)) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        }
    }

    @Override
    protected void onDisable() {
        if (mc != null && mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }
}
