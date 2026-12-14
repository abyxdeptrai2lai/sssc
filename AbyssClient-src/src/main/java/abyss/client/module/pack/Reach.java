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
    private final Setting blockReachPct = addAndReturn(Setting.number("BlockReachPct", 100, 100, 100, 5));
    private final Setting creativeBypass = addAndReturn(Setting.bool("CreativeBypass", false));

    private PlayerEntity trackedPlayer;
    private double originalEntityRange;
    private double originalBlockRange;
    private boolean captured;

    // In singleplayer the integrated server has a separate authoritative player.
    private ServerPlayerEntity trackedServerPlayer;
    private double originalServerEntityRange;
    private double originalServerBlockRange;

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

        double newEntityRange = originalEntityRange * entityPercent + extra;
        // Keep block interaction at vanilla range. Extending it client-side can make
        // placement appear locally and then be rejected by the integrated/remote server.
        // Reach is intended to extend entity interaction without breaking block placement.
        double newBlockRange = originalBlockRange;
        entity.setBaseValue(newEntityRange);
        block.setBaseValue(newBlockRange);

        // Keep the integrated server's authoritative player in sync in singleplayer.
        // A remote multiplayer server still controls its own reach validation.
        if (mc.getServer() != null) {
            ServerPlayerEntity serverPlayer = mc.getServer().getPlayerManager().getPlayer(mc.player.getUuid());
            if (serverPlayer != null) {
                if (trackedServerPlayer != serverPlayer) {
                    restoreServerReach();
                    trackedServerPlayer = serverPlayer;
                    EntityAttributeInstance serverEntity = serverPlayer.getAttributeInstance(
                        EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE
                    );
                    EntityAttributeInstance serverBlock = serverPlayer.getAttributeInstance(
                        EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE
                    );
                    if (serverEntity != null && serverBlock != null) {
                        originalServerEntityRange = serverEntity.getBaseValue();
                        originalServerBlockRange = serverBlock.getBaseValue();
                    } else {
                        trackedServerPlayer = null;
                    }
                }
                if (trackedServerPlayer != null) {
                    EntityAttributeInstance serverEntity = serverPlayer.getAttributeInstance(
                        EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE
                    );
                    EntityAttributeInstance serverBlock = serverPlayer.getAttributeInstance(
                        EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE
                    );
                    if (serverEntity != null) serverEntity.setBaseValue(newEntityRange);
                    if (serverBlock != null) serverBlock.setBaseValue(newBlockRange);
                }
            }
        } else {
            restoreServerReach();
        }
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
        restoreServerReach();
    }

    private void restoreServerReach() {
        if (trackedServerPlayer == null) return;
        EntityAttributeInstance entity = trackedServerPlayer.getAttributeInstance(
            EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE
        );
        EntityAttributeInstance block = trackedServerPlayer.getAttributeInstance(
            EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE
        );
        if (entity != null) entity.setBaseValue(originalServerEntityRange);
        if (block != null) block.setBaseValue(originalServerBlockRange);
        trackedServerPlayer = null;
    }
}
