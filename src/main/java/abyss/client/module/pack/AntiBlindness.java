package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.effect.StatusEffects;

public class AntiBlindness extends Module {
    private final Setting clearBlindnessSetting = addAndReturn(
        Setting.bool("ClearBlindness", true)
    );
    private final Setting clearDarknessSetting = addAndReturn(
        Setting.bool("ClearDarkness", true)
    );

    public AntiBlindness() {
        super("AntiBlindness", "Removes Blindness and Darkness status effects", Category.ESP);
        setVietnamese("Chống mù", "Tùy chọn loại bỏ hiệu ứng Blindness và Darkness");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (!isEnabled() || mc == null || mc.player == null) return;

        if (clearBlindnessSetting.isEnabled()
                && mc.player.hasStatusEffect(StatusEffects.BLINDNESS)) {
            mc.player.removeStatusEffect(StatusEffects.BLINDNESS);
        }

        if (clearDarknessSetting.isEnabled()
                && mc.player.hasStatusEffect(StatusEffects.DARKNESS)) {
            mc.player.removeStatusEffect(StatusEffects.DARKNESS);
        }
    }
}
