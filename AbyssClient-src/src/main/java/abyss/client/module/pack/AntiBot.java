package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;

public class AntiBot extends Module {
    private final Setting checkPing = addAndReturn(Setting.bool("CheckPing", true));
    private final Setting checkInvisible = addAndReturn(Setting.bool("CheckInvisible", false));
    private final Setting checkTabList = addAndReturn(Setting.bool("CheckTabList", true));
    private final Setting checkEntityAge = addAndReturn(Setting.bool("CheckEntityAge", true));
    private final Setting checkSwingHistory = addAndReturn(Setting.bool("CheckSwingHistory", false));
    private final Setting ignoreZeroPing = addAndReturn(Setting.bool("IgnoreZeroPing", true));
    private final Setting minAliveTicks = addAndReturn(Setting.number("MinAliveTicks", 40, 0, 200, 10));

    public AntiBot() {
        super("AntiBot", "Provides bot heuristics for player-targeting modules", Category.PVP);
        setVietnamese("Chống bot", "Lọc người chơi đáng nghi dựa trên tab, ping, trạng thái ẩn và tuổi thực thể");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public boolean isBot(PlayerEntity player) {
        if (!isEnabled() || player == null || mc == null || mc.getNetworkHandler() == null) return false;

        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
        if (checkTabList.isEnabled() && entry == null) return true;
        if (checkPing.isEnabled() && entry != null && !ignoreZeroPing.isEnabled() && entry.getLatency() <= 0) return true;
        if (checkInvisible.isEnabled() && player.isInvisible()) return true;
        if (checkEntityAge.isEnabled() && player.age < minAliveTicks.getValue()) return true;

        // Swing-history inspection is not exposed reliably by vanilla player state.
        return false;
    }

    @Override
    public void onTick() {
        // Filtering is queried by modules that select player targets.
    }
}
