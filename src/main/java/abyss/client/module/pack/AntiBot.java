package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public class AntiBot extends Module {
    private static AntiBot instance;
    public static boolean isBot(MinecraftClient mc, PlayerEntity player) {
        AntiBot module = instance;
        if (module == null || !module.isEnabled() || mc == null || player == null) return false;
        if (!player.isAlive() || player.isSpectator()) return true;
        if (module.s1.isEnabled() && player.isInvisible()) return true;
        if (module.getSetting("CheckEntityAge") != null && module.getSetting("CheckEntityAge").isEnabled()
                && player.age < module.getSetting("MinAliveTicks").getValue()) return true;
        if (module.getSetting("CheckTabList") != null && module.getSetting("CheckTabList").isEnabled()) {
            if (mc.getNetworkHandler() == null) return true;
            var entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
            if (entry == null) return true;
            if (module.s0.isEnabled() && module.getSetting("IgnoreZeroPing") != null
                    && module.getSetting("IgnoreZeroPing").isEnabled() && entry.getLatency() <= 0) return true;
        }
        return false;
    }
    private final Setting s0 = addAndReturn(Setting.bool("CheckPing", true));
    private final Setting s1 = addAndReturn(Setting.bool("CheckInvisible", false));

    public AntiBot() {
        super("AntiBot", "AntiBot (PVP)", Category.PVP);
        instance = this;
        addSetting(Setting.bool("CheckTabList", true));
        addSetting(Setting.bool("CheckEntityAge", true));
        addSetting(Setting.bool("CheckSwingHistory", false));
        addSetting(Setting.bool("IgnoreZeroPing", true));
        addSetting(Setting.number("MinAliveTicks", 40, 0, 200, 10));
        setVietnamese("Chống bot", "Tùy chỉnh chi tiết cho Chống bot (AntiBot)");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
