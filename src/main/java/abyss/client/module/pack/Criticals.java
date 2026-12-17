package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public final class Criticals extends Module {
    private final Setting mode = addAndReturn(Setting.mode("Mode", java.util.List.of("Updated", "Strict"), 0));

    public Criticals() {
        super("Criticals", "Attempts a critical-hit movement sequence when attacking on ground", Category.PVP);
        setVietnamese("Đòn chí mạng", "Hỗ trợ đòn đánh chí mạng khi đủ điều kiện");
    }

    private Setting addAndReturn(Setting setting) { addSetting(setting); return setting; }

    public static void beforeAttack() {
        Criticals module = getInstance();
        if (module == null || !module.isEnabled() || mc == null || mc.player == null || mc.getNetworkHandler() == null) return;
        if (!mc.player.isOnGround() || mc.player.isTouchingWater() || mc.player.isInLava()) return;
        double[] offsets = "Strict".equals(module.mode.getMode())
                ? new double[]{0.0625, 0.0, 0.0001, 0.0}
                : new double[]{0.000000271875, 0.0};
        for (double offset : offsets) {
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    mc.player.getX(), mc.player.getY() + offset, mc.player.getZ(), false));
        }
    }

    private static Criticals getInstance() {
        for (var module : abyss.client.module.ModuleManager.getInstance().getModules()) {
            if (module instanceof Criticals criticals) return criticals;
        }
        return null;
    }
}
