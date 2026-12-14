package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import abyss.client.util.PacketBypass;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class Blink extends Module {
    private static Blink instance;
    private static final ConcurrentLinkedQueue<Packet<?>> QUEUE = new ConcurrentLinkedQueue<>();
    private static volatile boolean flushing;
    private int heldTicks;
    public static boolean shouldHold(Packet<?> packet) {
        if (instance == null || !instance.isEnabled() || flushing || !(packet instanceof PlayerMoveC2SPacket)) return false;
        int max = instance.getSetting("MaxHoldTicks") == null ? 40 : instance.getSetting("MaxHoldTicks").getValue();
        int maxPackets = Math.max(8, Math.min(512, max * 8));
        if (QUEUE.size() >= maxPackets) flush();
        QUEUE.add(packet);
        return true;
    }
    private static void flush() {
        if (flushing) return;
        flushing = true;
        try {
            Packet<?> packet;
            while ((packet = QUEUE.poll()) != null) PacketBypass.sendPacket(packet);
        } finally {
            flushing = false;
        }
    }
    private final Setting s0 = addAndReturn(Setting.number("MaxHoldTicks", 40, 5, 200, 5));
    private final Setting s1 = addAndReturn(Setting.bool("AutoFlush", true));

    public Blink() {
        super("Blink", "Blink (EXPLOIT)", Category.EXPLOIT);
        instance = this;
        addSetting(Setting.bool("ShowDummyPlayer", true));
        addSetting(Setting.bool("AutoPulse", false));
        addSetting(Setting.number("PulsePackets", 20, 5, 100, 5));
        setVietnamese("Giữ gói tin tạm thời", "Tùy chỉnh chi tiết cho Giữ gói tin tạm thời (Blink)");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onEnable() {
        heldTicks = 0;
        QUEUE.clear();
    }

    @Override
    public void onDisable() {
        flush();
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) return;
        heldTicks++;
        Setting pulse = getSetting("PulsePackets");
        if (getSetting("AutoPulse").isEnabled() && pulse != null && QUEUE.size() >= pulse.getValue()) {
            flush();
            heldTicks = 0;
            return;
        }
        Setting max = getSetting("MaxHoldTicks");
        if (getSetting("AutoFlush").isEnabled() && max != null && heldTicks >= max.getValue()) {
            flush();
            heldTicks = 0;
        }
    }
}
