package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.text.Text;

public class AutoRespawn extends Module {
    private final Setting respawnDelaySetting = addAndReturn(Setting.number("RespawnDelay", 2, 0, 20, 1));
    private final Setting respawnDelayTicksSetting = addAndReturn(Setting.number("RespawnDelayTicks", 5, 0, 60, 5));
    private final Setting logDeathCoordsSetting = addAndReturn(Setting.bool("LogDeathCoords", true));
    private final Setting sendHomeCommandSetting = addAndReturn(Setting.bool("SendHomeCommand", false));

    private int deathTicks;
    private boolean respawnRequested;
    private boolean deathLogged;

    public AutoRespawn() {
        super("AutoRespawn", "Automatically requests respawn after the configured delay", Category.SURVIVAL);
        setVietnamese("Tự hồi sinh", "Tự yêu cầu hồi sinh sau khoảng chờ đã cài đặt");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onEnable() {
        deathTicks = 0;
        respawnRequested = false;
        deathLogged = false;
    }

    @Override
    protected void onDisable() {
        deathTicks = 0;
        respawnRequested = false;
        deathLogged = false;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) {
            deathTicks = 0;
            respawnRequested = false;
            deathLogged = false;
            return;
        }

        if (!mc.player.isDead()) {
            if (respawnRequested && sendHomeCommandSetting.isEnabled() && mc.getNetworkHandler() != null) {
                mc.getNetworkHandler().sendChatCommand("home");
            }
            deathTicks = 0;
            respawnRequested = false;
            deathLogged = false;
            return;
        }

        if (!deathLogged && logDeathCoordsSetting.isEnabled()) {
            var pos = mc.player.getBlockPos();
            mc.player.sendMessage(Text.literal("Bạn đã chết tại: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()), false);
            deathLogged = true;
        }

        if (respawnRequested) return;

        deathTicks++;
        int delay = Math.max(respawnDelayTicksSetting.getValue(), respawnDelaySetting.getValue() * 20);
        if (deathTicks >= delay) {
            mc.player.requestRespawn();
            respawnRequested = true;
        }
    }
}
