package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.network.PlayerListEntry;

public class TPSMeter extends Module {
    private final Setting sampleWindow = addAndReturn(Setting.number("SampleWindow", 20, 5, 100, 5));
    private final Setting showPing = addAndReturn(Setting.bool("ShowPing", true));
    private final Setting showInHud = addAndReturn(Setting.bool("ShowInHud", true));
    private final Setting sampleSeconds = addAndReturn(Setting.number("SampleSeconds", 5, 1, 20, 1));

    private long lastWorldTime = -1L;
    private long lastSampleNanos;
    private long accumulatedTicks;
    private double measuredTps = 20.0;

    public TPSMeter() {
        super("TPSMeter", "Measures approximate server tick rate and ping", Category.MISC);
        setVietnamese("Đo TPS server", "Hiển thị TPS ước tính và ping trong HUD");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onEnable() {
        resetSample();
    }

    @Override
    protected void onDisable() {
        resetSample();
        measuredTps = 20.0;
    }

    private void resetSample() {
        lastWorldTime = -1L;
        lastSampleNanos = System.nanoTime();
        accumulatedTicks = 0L;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) {
            resetSample();
            return;
        }

        long now = System.nanoTime();
        long worldTime = mc.world.getTime();
        if (lastWorldTime < 0L) {
            lastWorldTime = worldTime;
            lastSampleNanos = now;
            return;
        }

        long delta = worldTime - lastWorldTime;
        if (delta > 0L && delta < 200L) accumulatedTicks += delta;
        lastWorldTime = worldTime;

        long elapsed = now - lastSampleNanos;
        long interval = sampleSeconds.getValue() * 1_000_000_000L;
        if (elapsed >= interval && accumulatedTicks >= sampleWindow.getValue()) {
            double seconds = elapsed / 1_000_000_000.0;
            measuredTps = Math.max(0.0, Math.min(20.0, accumulatedTicks / seconds));
            accumulatedTicks = 0L;
            lastSampleNanos = now;
        }
    }

    public boolean showInHud() { return showInHud.isEnabled(); }
    public boolean showPing() { return showPing.isEnabled(); }
    public double getMeasuredTps() { return measuredTps; }

    public int getPing() {
        if (mc == null || mc.player == null || mc.getNetworkHandler() == null) return -1;
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return entry == null ? -1 : entry.getLatency();
    }
}
