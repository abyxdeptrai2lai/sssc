package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;

public class AutoGG extends Module {
    private static AutoGG instance;
    private int pendingTicks = -1;
    private long lastSentAt;
    public static void handleIncomingText(String message) {
        AutoGG module = instance;
        if (module == null || !module.isEnabled() || message == null) return;
        String lower = message.toLowerCase(java.util.Locale.ROOT);
        boolean win = lower.matches("(?s).*(\\byou won\\b|\\bvictory\\b|\\bwinner\\b|\\bhas won\\b|\\bteam .* won\\b|\\bmatch complete\\b|\\bgame over\\b).*");
        if (!win) return;
        if (System.currentTimeMillis() - module.lastSentAt < 8000L) return;
        Setting delay = module.getSetting("DelayTicks");
        Setting seconds = module.getSetting("SendDelaySec");
        module.pendingTicks = delay != null ? delay.getValue()
            : seconds != null ? seconds.getValue() * 20 : 20;
    }
    private final Setting s0 = addAndReturn(Setting.number("SendDelaySec", 1, 0, 10, 1));
    private final Setting s1 = addAndReturn(Setting.bool("OnlyWin", false));

    public AutoGG() {
        super("AutoGG", "AutoGG (MISC)", Category.MISC);
        instance = this;
        addSetting(Setting.number("DelayTicks", 10, 0, 60, 5));
        addSetting(Setting.bool("OnWinOnly", true));
        setVietnamese("Tự chào GG", "Tùy chỉnh chi tiết cho Tự chào GG (AutoGG)");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.getNetworkHandler() == null || pendingTicks < 0) return;
        if (pendingTicks > 0) {
            pendingTicks--;
            return;
        }
        mc.getNetworkHandler().sendChatMessage("gg");
        lastSentAt = System.currentTimeMillis();
        pendingTicks = -1;
    }
}
