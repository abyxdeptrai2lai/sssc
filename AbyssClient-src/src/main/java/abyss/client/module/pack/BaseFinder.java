package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class BaseFinder extends Module {
    private static final int RADIUS_XZ = 24;
    private static final int RADIUS_Y = 16;
    private static final int MAX_TARGETS = 250;
    private static final long SCAN_INTERVAL_MS = 300L;

    public boolean tracerLines = true;

    private final List<BlockPos> foundBlocks = new ArrayList<>();
    private long lastScanMs = 0L;
    private BlockPos lastOrigin = null;

    public BaseFinder() {
        super("BaseFinder", "Detects player base blocks (chests, shulkers, crafting/furnaces, beacons)", Category.MISC);
    }

    @Override
    public void onEnable() {
        lastScanMs = 0L;
        lastOrigin = null;
        foundBlocks.clear();
        rescanIfNeeded(true);
    }

    @Override
    public void onDisable() {
        foundBlocks.clear();
        lastOrigin = null;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        rescanIfNeeded(false);
    }

    public boolean isBaseBlock(Block block) {
        if (block == null) return false;
        return block == Blocks.CHEST
            || block == Blocks.TRAPPED_CHEST
            || block == Blocks.ENDER_CHEST
            || block == Blocks.BARREL
            || block == Blocks.SHULKER_BOX
            || block == Blocks.WHITE_SHULKER_BOX
            || block == Blocks.ORANGE_SHULKER_BOX
            || block == Blocks.MAGENTA_SHULKER_BOX
            || block == Blocks.LIGHT_BLUE_SHULKER_BOX
            || block == Blocks.YELLOW_SHULKER_BOX
            || block == Blocks.LIME_SHULKER_BOX
            || block == Blocks.PINK_SHULKER_BOX
            || block == Blocks.GRAY_SHULKER_BOX
            || block == Blocks.LIGHT_GRAY_SHULKER_BOX
            || block == Blocks.CYAN_SHULKER_BOX
            || block == Blocks.PURPLE_SHULKER_BOX
            || block == Blocks.BLUE_SHULKER_BOX
            || block == Blocks.BROWN_SHULKER_BOX
            || block == Blocks.GREEN_SHULKER_BOX
            || block == Blocks.RED_SHULKER_BOX
            || block == Blocks.BLACK_SHULKER_BOX
            || block == Blocks.CRAFTING_TABLE
            || block == Blocks.FURNACE
            || block == Blocks.BLAST_FURNACE
            || block == Blocks.SMOKER
            || block == Blocks.ENCHANTING_TABLE
            || block == Blocks.ANVIL
            || block == Blocks.CHIPPED_ANVIL
            || block == Blocks.DAMAGED_ANVIL
            || block == Blocks.BEACON;
    }

    public List<BlockPos> getFoundBlocks() {
        if (!isEnabled()) return Collections.emptyList();
        rescanIfNeeded(false);
        return foundBlocks;
    }

    private void rescanIfNeeded(boolean force) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) {
            foundBlocks.clear();
            return;
        }

        BlockPos origin = mc.player.getBlockPos();
        long now = System.currentTimeMillis();
        boolean moved = lastOrigin == null || origin.getSquaredDistance(lastOrigin) >= 4.0;

        if (!force && !moved && (now - lastScanMs) < SCAN_INTERVAL_MS) {
            return;
        }

        lastScanMs = now;
        lastOrigin = origin;

        List<BlockPos> next = new ArrayList<>(128);
        BlockPos.Mutable pos = new BlockPos.Mutable();

        int minX = origin.getX() - RADIUS_XZ;
        int maxX = origin.getX() + RADIUS_XZ;
        int minY = Math.max(mc.world.getBottomY(), origin.getY() - RADIUS_Y);
        int maxY = Math.min(mc.world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, origin.getX(), origin.getZ()) - 1, origin.getY() + RADIUS_Y);
        int minZ = origin.getZ() - RADIUS_XZ;
        int maxZ = origin.getZ() + RADIUS_XZ;

        outer:
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    if (isBaseBlock(mc.world.getBlockState(pos).getBlock())) {
                        next.add(pos.toImmutable());
                        if (next.size() >= MAX_TARGETS) {
                            break outer;
                        }
                    }
                }
            }
        }

        foundBlocks.clear();
        foundBlocks.addAll(next);
    }
}
