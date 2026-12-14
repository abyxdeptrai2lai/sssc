package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;

public class TPSMeter extends Module {
    private static TPSMeter instance;
    private static final Deque<Double> SAMPLES = new ArrayDeque<>();
    private static long lastUpdateMillis;
    public static void recordWorldTimeUpdate() {
        TPSMeter module = instance;
        if (module == null || !module.isEnabled()) {
            lastUpdateMillis = 0L;
            SAMPLES.clear();
            return;
        }
        long now = System.currentTimeMillis();
        if (lastUpdateMillis > 0L) {
            long elapsed = now - lastUpdateMillis;
            if (elapsed >= 100L && elapsed <= 10000L) {
                double tps = Math.max(0.0, Math.min(20.0, 20000.0 / elapsed));
                SAMPLES.addLast(tps);
                int window = Math.max(5, module.getSetting("SampleWindow") == null
                    ? 20 : module.getSetting("SampleWindow").getValue());
                while (SAMPLES.size() > window) SAMPLES.removeFirst();
            }
        }
        lastUpdateMillis = now;
    }
    public static String getHudLine(MinecraftClient mc) {
        if (instance == null || !instance.isEnabled() || mc == null || mc.player == null) return "";
        double average = 20.0;
        if (!SAMPLES.isEmpty()) {
            double sum = 0.0;
            for (double sample : SAMPLES) sum += sample;
            average = sum / SAMPLES.size();
        }
        String line = String.format(Locale.ROOT, "TPS: %.1f", average);
        Setting showPing = instance.getSetting("ShowPing");
        if (showPing == null || showPing.isEnabled()) {
            int ping = -1;
            if (mc.getNetworkHandler() != null) {
                var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            line += ping >= 0 ? "  Ping: " + ping + "ms" : "  Ping: --";
        }
        return line;
    }
    private final Setting s0 = addAndReturn(Setting.number("SampleWindow", 20, 5, 100, 5));
    private final Setting s1 = addAndReturn(Setting.bool("ShowPing", true));

    public TPSMeter() {
        super("TPSMeter", "TPSMeter (MISC)", Category.MISC);
        instance = this;
        addSetting(Setting.bool("ShowInHud", true));
        addSetting(Setting.number("SampleSeconds", 5, 1, 20, 1));
        setVietnamese("Đo TPS server", "Tùy chỉnh chi tiết cho Đo TPS server (TPSMeter)");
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
