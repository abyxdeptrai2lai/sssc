package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public class Reach extends Module {
    private final Setting extraReach = addAndReturn(Setting.number("ExtraReach", 2, 0, 6, 1));
    private final Setting entityReachPct = addAndReturn(Setting.number("EntityReachPct", 150, 100, 250, 5));
    private final Setting blockReachPct = addAndReturn(Setting.number("BlockReachPct", 150, 100, 250, 5));
    private final Setting creativeBypass = addAndReturn(Setting.bool("CreativeBypass", false));

    private PlayerEntity trackedPlayer;
    private double originalEntityRange;
    private double originalBlockRange;
    private boolean captured;

    // The integrated server has its own authoritative player in singleplayer.
    private ServerPlayerEntity trackedServerPlayer;
    private double originalServerEntityRange;
    private double originalServerBlockRange;

    public Reach() {
        super("Reach", "Adjusts local entity and block interaction ranges", Category.PVP);
        setVietnamese("Tăng tầm đánh", "Điều chỉnh tầm tương tác với thực thể và khối");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onEnable() { applyReach(); }

    @Override
    public void onTick() { applyReach(); }

    @Override
    protected void onDisable() { restoreReach(); }

    private void applyReach() {
        if (mc == null || mc.player == null || mc.world == null
                || (mc.player.isCreative() && !creativeBypass.isEnabled())) {
            restoreReach();
            return;
        }

        if (trackedPlayer != mc.player || !captured) {
            restoreReach();
            trackedPlayer = mc.player;
            EntityAttributeInstance entity = trackedPlayer.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
            EntityAttributeInstance block = trackedPlayer.getAttributeInstance(EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE);
            if (entity == null || block == null) {
                trackedPlayer = null;
                return;
            }
            originalEntityRange = entity.getBaseValue();
            originalBlockRange = block.getBaseValue();
            captured = true;
        }

        EntityAttributeInstance entity = trackedPlayer.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
        EntityAttributeInstance block = trackedPlayer.getAttributeInstance(EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE);
        if (entity == null || block == null) return;

        double newEntityRange = originalEntityRange * (entityReachPct.getValue() / 100.0) + extraReach.getValue();
        double newBlockRange = originalBlockRange * (blockReachPct.getValue() / 100.0) + extraReach.getValue();
        entity.setBaseValue(newEntityRange);
        block.setBaseValue(newBlockRange);

        // In singleplayer, mirror both ranges on the authoritative integrated-server player.
        // Remote servers still validate interactions using their own rules and may reject extra reach.
        if (mc.getServer() != null) {
            ServerPlayerEntity serverPlayer = mc.getServer().getPlayerManager().getPlayer(mc.player.getUuid());
            if (serverPlayer != trackedServerPlayer) {
                restoreServerReach();
                trackedServerPlayer = serverPlayer;
                if (serverPlayer != null) {
                    EntityAttributeInstance serverEntity = serverPlayer.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
                    EntityAttributeInstance serverBlock = serverPlayer.getAttributeInstance(EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE);
                    if (serverEntity != null && serverBlock != null) {
                        originalServerEntityRange = serverEntity.getBaseValue();
                        originalServerBlockRange = serverBlock.getBaseValue();
                    } else {
                        trackedServerPlayer = null;
                    }
                }
            }
            if (trackedServerPlayer != null) {
                EntityAttributeInstance serverEntity = trackedServerPlayer.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
                EntityAttributeInstance serverBlock = trackedServerPlayer.getAttributeInstance(EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE);
                if (serverEntity != null) serverEntity.setBaseValue(newEntityRange);
                if (serverBlock != null) serverBlock.setBaseValue(newBlockRange);
            }
        } else {
            restoreServerReach();
        }
    }

    private void restoreReach() {
        if (captured && trackedPlayer != null) {
            EntityAttributeInstance entity = trackedPlayer.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
            EntityAttributeInstance block = trackedPlayer.getAttributeInstance(EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE);
            if (entity != null) entity.setBaseValue(originalEntityRange);
            if (block != null) block.setBaseValue(originalBlockRange);
        }
        trackedPlayer = null;
        captured = false;
        restoreServerReach();
    }

    private void restoreServerReach() {
        if (trackedServerPlayer == null) return;
        EntityAttributeInstance entity = trackedServerPlayer.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
        EntityAttributeInstance block = trackedServerPlayer.getAttributeInstance(EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE);
        if (entity != null) entity.setBaseValue(originalServerEntityRange);
        if (block != null) block.setBaseValue(originalServerBlockRange);
        trackedServerPlayer = null;
    }
}
