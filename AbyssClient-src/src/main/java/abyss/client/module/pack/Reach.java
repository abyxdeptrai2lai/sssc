package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;

public class Reach extends Module {
    private final Setting extraReach = addAndReturn(Setting.number("ExtraReach", 2, 0, 6, 1));
    private final Setting entityReachPct = addAndReturn(Setting.number("EntityReachPct", 150, 100, 250, 5));
    private final Setting blockReachPct = addAndReturn(Setting.number("BlockReachPct", 180, 100, 300, 5));
    private final Setting creativeBypass = addAndReturn(Setting.bool("CreativeBypass", false));

    private PlayerEntity trackedPlayer;
    private double originalEntityRange;
    private double originalBlockRange;
    private boolean captured;

    public Reach() {
        super("Reach", "Adjusts the local player's entity and block interaction ranges", Category.PVP);
        setVietnamese("Tăng tầm đánh", "Điều chỉnh tầm tương tác với thực thể và khối");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onEnable() {
        applyReach();
    }

    @Override
    public void onTick() {
        applyReach();
    }

    @Override
    protected void onDisable() {
        restoreReach();
    }

    private void applyReach() {
        if (mc == null || mc.player == null || mc.world == null) {
            restoreReach();
            return;
        }

        if (mc.player.isCreative() && !creativeBypass.isEnabled()) {
            restoreReach();
            return;
        }

        if (trackedPlayer != mc.player || !captured) {
            restoreReach();
            trackedPlayer = mc.player;
            EntityAttributeInstance entity = trackedPlayer.getAttributeInstance(
                EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE
            );
            EntityAttributeInstance block = trackedPlayer.getAttributeInstance(
                EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE
            );
            if (entity == null || block == null) {
                trackedPlayer = null;
                captured = false;
                return;
            }

            originalEntityRange = entity.getBaseValue();
            originalBlockRange = block.getBaseValue();
            captured = true;
        }

        EntityAttributeInstance entity = trackedPlayer.getAttributeInstance(
            EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE
        );
        EntityAttributeInstance block = trackedPlayer.getAttributeInstance(
            EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE
        );
        if (entity == null || block == null) return;

        double entityPercent = entityReachPct.getValue() / 100.0;
        double blockPercent = blockReachPct.getValue() / 100.0;
        double extra = extraReach.getValue();

        entity.setBaseValue(originalEntityRange * entityPercent + extra);
        block.setBaseValue(originalBlockRange * blockPercent);
    }

    private void restoreReach() {
        if (!captured || trackedPlayer == null) return;

        EntityAttributeInstance entity = trackedPlayer.getAttributeInstance(
            EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE
        );
        EntityAttributeInstance block = trackedPlayer.getAttributeInstance(
            EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE
        );

        if (entity != null) entity.setBaseValue(originalEntityRange);
        if (block != null) block.setBaseValue(originalBlockRange);

        trackedPlayer = null;
        captured = false;
    }
}
