package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;

public class Fullbright extends Module {
    private final Setting brightModeSetting = addAndReturn(Setting.mode("BrightMode", List.of("Gamma", "NightVision", "Both"), 2));
    private final Setting gammaStrengthPctSetting = addAndReturn(Setting.number("GammaStrengthPct", 1000, 100, 1500, 100));

    private boolean gammaSaved;
    private double previousGamma;
    private boolean hadNightVisionBeforeEnable;

    public Fullbright() {
        super("Fullbright", "Makes dark caves and night clearly visible", Category.ESP);
        setVietnamese("Sáng toàn màn hình", "Soi sáng hang động và ban đêm rõ ràng");
    }

    @Override
    protected void onEnable() {
        hadNightVisionBeforeEnable = mc != null && mc.player != null
            && mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION);
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.options == null) return;

        String mode = brightModeSetting.formatValue();
        boolean useGamma = "Gamma".equalsIgnoreCase(mode) || "Both".equalsIgnoreCase(mode);
        boolean useNightVision = "NightVision".equalsIgnoreCase(mode) || "Both".equalsIgnoreCase(mode);

        if (useGamma) {
            if (!gammaSaved) {
                previousGamma = mc.options.getGamma().getValue();
                gammaSaved = true;
            }
            double requested = gammaStrengthPctSetting.getValue() / 1000.0;
            mc.options.getGamma().setValue(MathHelper.clamp(requested, 0.0, 1.0));
        } else {
            restoreGamma();
        }

        if (useNightVision) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        } else {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    private void restoreGamma() {
        if (gammaSaved && mc != null && mc.options != null) {
            mc.options.getGamma().setValue(previousGamma);
        }
        gammaSaved = false;
    }

    @Override
    protected void onDisable() {
        restoreGamma();
        if (mc != null && mc.player != null && !hadNightVisionBeforeEnable) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
        hadNightVisionBeforeEnable = false;
    }
}
