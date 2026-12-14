package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;

public class NoSwing extends Module {
    private static NoSwing instance;
    public static boolean shouldBlockServerPacket(Packet<?> packet) {
        if (instance == null || !instance.isEnabled() || !(packet instanceof HandSwingC2SPacket)) return false;
        Setting setting = instance.getSetting("ServerPacket");
        return setting != null && setting.isEnabled();
    }
    public static boolean shouldCancelClientSwing() {
        if (instance == null || !instance.isEnabled()) return false;
        Setting mode = instance.getSetting("SwingCancelMode");
        return mode != null && "ClientAndServer".equalsIgnoreCase(mode.getMode());
    }
    private final Setting s0 = addAndReturn(Setting.bool("ClientSwing", false));
    private final Setting s1 = addAndReturn(Setting.bool("ServerPacket", true));

    public NoSwing() {
        super("NoSwing", "NoSwing (EXPLOIT)", Category.EXPLOIT);
        instance = this;
        addSetting(Setting.mode("SwingCancelMode", java.util.List.of("ServerOnly", "ClientAndServer"), 0));
        setVietnamese("Ẩn vung tay", "Tùy chỉnh chi tiết cho Ẩn vung tay (NoSwing)");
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
