package abyss.client.util;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;

public class PacketBypass {
    private static final Set<Packet<?>> BYPASS_PACKETS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Set<Class<? extends Packet<?>>> BLOCKED_TYPES = ConcurrentHashMap.newKeySet();

    public static void checkPacketFlow() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.getNetworkHandler() == null) {
            BYPASS_PACKETS.clear();
        }
    }

    public static void sendPacket(Packet<?> packet) {
        if (packet == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getNetworkHandler() == null) return;
        BYPASS_PACKETS.add(packet);
        try {
            mc.getNetworkHandler().sendPacket(packet);
        } finally {
            BYPASS_PACKETS.remove(packet);
        }
    }

    public static void blockType(Class<? extends Packet<?>> packetClass) {
        if (packetClass != null) {
            BLOCKED_TYPES.add(packetClass);
        }
    }

    public static void unblockType(Class<? extends Packet<?>> packetClass) {
        if (packetClass != null) {
            BLOCKED_TYPES.remove(packetClass);
        }
    }

    public static boolean shouldBlock(Packet<?> packet) {
        if (packet == null) return false;
        if (BYPASS_PACKETS.remove(packet)) return false;
        return BLOCKED_TYPES.contains(packet.getClass());
    }
}
