package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.List;

/** Separate V2 variant; the original CriticalHits module remains untouched. */
public class CriticalHitsV2 extends Module {
    public CriticalHitsV2() {
        super("CriticalHitsV2", "CriticalHits V2", Category.PVP);
        addSetting(Setting.mode("CritModeV2", List.of("Jump", "MiniHop", "Packet"), 0));
        addSetting(Setting.bool("WeaponOnlyV2", true));
        addSetting(Setting.bool("PauseOnLiquidV2", true));
        addSetting(Setting.bool("PauseOnLadderV2", true));
        addSetting(Setting.bool("OnlyWithSwordV2", false));
        setVietnamese("Đánh chí mạng V2", "Bản V2 riêng của module CriticalHits");
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
