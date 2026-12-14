package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class AutoLog extends Module {
    private final Setting logHealth = addAndReturn(Setting.number("LogHealth", 4, 1, 14, 1));
    private final Setting onLowTotem = addAndReturn(Setting.bool("OnLowTotem", false));
    private final Setting disconnectHealth = addAndReturn(Setting.number("DisconnectHealth", 6, 1, 19, 1));
    private final Setting logOnNoTotems = addAndReturn(Setting.bool("LogOnNoTotems", true));
    private final Setting logOnEnemyNear = addAndReturn(Setting.bool("LogOnEnemyNear", false));
    private final Setting enemyRadius = addAndReturn(Setting.number("EnemyRadius", 16, 4, 64, 4));
    private final Setting autoDisableAfterLog = addAndReturn(Setting.bool("AutoDisableAfterLog", true));

    private boolean triggered;

    public AutoLog() {
        super("AutoLog", "Disconnects when configured danger conditions are met", Category.SURVIVAL);
        setVietnamese("Tự thoát khi nguy cấp", "Tự ngắt kết nối khi máu hoặc điều kiện nguy hiểm đạt ngưỡng");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onEnable() {
        triggered = false;
    }

    @Override
    public void onTick() {
        if (triggered || mc == null || mc.player == null || mc.world == null) return;

        float healthLimit = Math.max(1, Math.min(logHealth.getValue(), disconnectHealth.getValue()));
        boolean lowHealth = mc.player.getHealth() <= healthLimit;
        boolean noTotems = logOnNoTotems.isEnabled() && countTotems() == 0;
        boolean lowTotem = onLowTotem.isEnabled() && countTotems() <= 1;
        boolean enemyNear = logOnEnemyNear.isEnabled() && hasNearbyPlayer();

        if (!(lowHealth || noTotems || lowTotem || enemyNear)) return;
        triggered = true;
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().getConnection().disconnect(Text.literal("Abyss Client: AutoLog safety disconnect"));
        }
        if (autoDisableAfterLog.isEnabled()) setEnabled(false);
    }

    private int countTotems() {
        int count = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                count += mc.player.getInventory().getStack(i).getCount();
            }
        }
        return count;
    }

    private boolean hasNearbyPlayer() {
        double rangeSq = enemyRadius.getValue() * enemyRadius.getValue();
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || player.isSpectator() || !player.isAlive()) continue;
            if (mc.player.squaredDistanceTo(player) <= rangeSq) return true;
        }
        return false;
    }

    @Override
    protected void onDisable() {
        triggered = false;
    }
}
