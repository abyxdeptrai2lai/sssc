package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

/** Incremental scanner for selected block ESP targets in loaded client-world data. */
public class BlockESP extends Module {
    private static final int MAX_RESULTS = 300;
    private static final int CHECKS_PER_TICK = 800;
    private static final long RESCAN_INTERVAL_MS = 2000L;

    private final Setting blockScan = addAndReturn(Setting.number("BlockScan", 32, 8, 96, 8));
    private final Setting oreFilter = addAndReturn(Setting.bool("OreFilter", true));
    private final Setting ancientDebris = addAndReturn(Setting.bool("AncientDebris", true));
    private final Setting diamondOre = addAndReturn(Setting.bool("DiamondOre", true));
    private final Setting emeraldOre = addAndReturn(Setting.bool("EmeraldOre", true));
    private final Setting spawnerBlock = addAndReturn(Setting.bool("SpawnerBlock", true));
    private final Setting portalBlock = addAndReturn(Setting.bool("PortalBlock", false));
    private final Setting searchRange = addAndReturn(Setting.number("SearchRange", 32, 8, 64, 8));

    private final List<BlockPos> foundBlocks = new ArrayList<>();
    private final List<BlockPos> scanResults = new ArrayList<>();
    private int minX, maxX, minY, maxY, minZ, maxZ, scanX, scanY, scanZ;
    private boolean scanning;
    private boolean scanRequested = true;
    private BlockPos lastOrigin;
    private long lastScanMs;

    public BlockESP() {
        super("BlockESP", "BlockESP (ESP)", Category.ESP);
        setVietnamese("ESP block chọn", "Hiển thị block được chọn trong phạm vi quét");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public List<BlockPos> getFoundBlocks() {
        return isEnabled() ? foundBlocks : Collections.emptyList();
    }

    @Override
    public void onEnable() {
        scanRequested = true;
        scanning = false;
        foundBlocks.clear();
        scanResults.clear();
        lastOrigin = null;
    }

    @Override
    public void onDisable() {
        scanning = false;
        scanRequested = false;
        foundBlocks.clear();
        scanResults.clear();
        lastOrigin = null;
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!isEnabled() || mc == null || mc.player == null || mc.world == null) {
            scanning = false;
            foundBlocks.clear();
            return;
        }

        BlockPos origin = mc.player.getBlockPos();
        long now = System.currentTimeMillis();
        int range = Math.min(blockScan.getValue(), searchRange.getValue());
        boolean moved = lastOrigin == null || origin.getSquaredDistance(lastOrigin) >= 16.0;
        if (!scanning && (scanRequested || moved || now - lastScanMs >= RESCAN_INTERVAL_MS)) {
            beginScan(mc, origin, range, now);
        }
        if (scanning) processBatch(mc);
    }

    private void beginScan(MinecraftClient mc, BlockPos origin, int range, long now) {
        lastOrigin = origin.toImmutable();
        minX = origin.getX() - range;
        maxX = origin.getX() + range;
        minY = Math.max(mc.world.getBottomY(), origin.getY() - 16);
        maxY = Math.min(mc.world.getTopY() - 1, origin.getY() + 16);
        minZ = origin.getZ() - range;
        maxZ = origin.getZ() + range;
        scanX = minX;
        scanY = minY;
        scanZ = minZ;
        scanResults.clear();
        scanning = true;
        scanRequested = false;
        lastScanMs = now;
    }

    private void processBatch(MinecraftClient mc) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        int checked = 0;
        while (scanning && checked < CHECKS_PER_TICK) {
            pos.set(scanX, scanY, scanZ);
            Block block = mc.world.getBlockState(pos).getBlock();
            if (isTarget(block)) {
                scanResults.add(pos.toImmutable());
                if (scanResults.size() >= MAX_RESULTS) scanning = false;
            }
            advance();
            checked++;
        }
        if (!scanning) {
            foundBlocks.clear();
            foundBlocks.addAll(scanResults);
            scanResults.clear();
        }
    }

    private boolean isTarget(Block block) {
        if (oreFilter.isEnabled()) {
            if (ancientDebris.isEnabled() && block == Blocks.ANCIENT_DEBRIS) return true;
            if (diamondOre.isEnabled() && (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE)) return true;
            if (emeraldOre.isEnabled() && (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE)) return true;
        } else if (isAnyOre(block)) {
            return true;
        }
        if (spawnerBlock.isEnabled() && block == Blocks.SPAWNER) return true;
        return portalBlock.isEnabled() && (block == Blocks.NETHER_PORTAL || block == Blocks.END_PORTAL);
    }

    private boolean isAnyOre(Block block) {
        return block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE
            || block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE
            || block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE
            || block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE
            || block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE
            || block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE
            || block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE
            || block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE
            || block == Blocks.NETHER_GOLD_ORE || block == Blocks.NETHER_QUARTZ_ORE
            || block == Blocks.ANCIENT_DEBRIS;
    }

    private void advance() {
        scanZ++;
        if (scanZ > maxZ) {
            scanZ = minZ;
            scanY++;
            if (scanY > maxY) {
                scanY = minY;
                scanX++;
                if (scanX > maxX) scanning = false;
            }
        }
    }
}
