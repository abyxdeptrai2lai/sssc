package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Fullbright V2 with selectable gamma and Night Vision methods. */
public final class FullbrightV2 extends Module {
    private final Setting mode = addAndReturn(Setting.mode("Mode", List.of("Gamma", "NightVision", "Both"), 2));
    private final Setting gammaLevel = addAndReturn(Setting.number("GammaLevel", 1000, 100, 1000, 50));
    private boolean gammaCaptured;
    private double oldGamma;
    private boolean hadNightVision;

    public FullbrightV2() {
        super("Fullbright V2", "Brightens dark areas using gamma and/or Night Vision", Category.ESP);
        setVietnamese("Fullbright V2", "Tăng độ sáng bằng gamma và/hoặc Night Vision");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onEnable() {
        hadNightVision = mc != null && mc.player != null
                && mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION);
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.options == null) return;
        String selected = mode.getMode();
        boolean gamma = "Gamma".equals(selected) || "Both".equals(selected);
        boolean nightVision = "NightVision".equals(selected) || "Both".equals(selected);

        if (gamma) {
            if (!gammaCaptured) {
                oldGamma = mc.options.getGamma().getValue();
                gammaCaptured = true;
            }
            mc.options.getGamma().setValue(Math.max(0.1, Math.min(1.0, gammaLevel.getValue() / 1000.0)));
        } else {
            restoreGamma();
        }

        if (nightVision) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 220, 0, false, false, false));
        } else if (!hadNightVision) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    private void restoreGamma() {
        if (gammaCaptured && mc != null && mc.options != null) {
            mc.options.getGamma().setValue(oldGamma);
        }
        gammaCaptured = false;
    }

    @Override
    protected void onDisable() {
        restoreGamma();
        if (mc != null && mc.player != null && !hadNightVision) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
        hadNightVision = false;
    }
}
