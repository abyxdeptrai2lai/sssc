package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

/**
 * Xray scanner processes a small slice each client tick instead of scanning
 * the entire nearby volume in one tick. This avoids large frame-time spikes.
 */
public class Xray extends Module {
    private static volatile Xray INSTANCE;
    private static final int RADIUS_XZ = 12;
    private static final int RADIUS_Y = 8;
    private static final int MAX_ORES = 450;
    private static final int CHECKS_PER_TICK = 400;
    private static final long SCAN_INTERVAL_MS = 1800L;

    public boolean throughWalls = true;
    public boolean tracerLines = true;
    public boolean diamond = true;
    public boolean emerald = true;
    public boolean gold = true;
    public boolean ancientDebris = true;
    public boolean redstone = true;
    public boolean lapis = true;
    public boolean iron = true;

    private final Map<String, Boolean> options = new LinkedHashMap<>();
    private final List<BlockPos> foundOres = new ArrayList<>();
    private final List<BlockPos> scanResults = new ArrayList<>(256);

    private long lastScanMs;
    private BlockPos lastOrigin;
    private BlockPos scanOrigin;
    private boolean scanActive;
    private boolean scanRequested = true;

    private int minX, maxX, minY, maxY, minZ, maxZ;
    private int scanX, scanY, scanZ;

    private final Setting throughWallsSetting = addAndReturn(Setting.bool("ThroughWalls", true));
    private final Setting tracerLinesSetting = addAndReturn(Setting.bool("TracerLines", true));
    private final Setting diamondSetting = addAndReturn(Setting.bool("Diamond", true));
    private final Setting emeraldSetting = addAndReturn(Setting.bool("Emerald", true));
    private final Setting goldSetting = addAndReturn(Setting.bool("Gold", true));
    private final Setting ancientDebrisSetting = addAndReturn(Setting.bool("AncientDebris", true));
    private final Setting redstoneSetting = addAndReturn(Setting.bool("Redstone", true));
    private final Setting lapisSetting = addAndReturn(Setting.bool("Lapis", true));
    private final Setting ironSetting = addAndReturn(Setting.bool("Iron", true));

    public Xray() {
        super("Xray", "World-anchored ore ESP with per-ore toggles and tracer beam", Category.ESP);
        INSTANCE = this;
        syncFromFields();
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public static boolean shouldHide(net.minecraft.block.BlockState state) {
        Xray x = INSTANCE;
        if (x == null || !x.isEnabled() || state == null || state.isAir() || !x.throughWalls) return false;

        Block block = state.getBlock();
        if (x.isTargetOre(block) || block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST || block == Blocks.SPAWNER) return false;

        return block == Blocks.STONE || block == Blocks.DEEPSLATE || block == Blocks.DIRT || block == Blocks.GRAVEL
            || block == Blocks.NETHERRACK || block == Blocks.END_STONE || block == Blocks.SAND || block == Blocks.RED_SAND
            || block == Blocks.GRASS_BLOCK || block == Blocks.COBBLESTONE || block == Blocks.TUFF || block == Blocks.ANDESITE
            || block == Blocks.DIORITE || block == Blocks.GRANITE;
    }

    private void syncFieldsFromSettings() {
        throughWalls = throughWallsSetting.isEnabled();
        tracerLines = tracerLinesSetting.isEnabled();
        diamond = diamondSetting.isEnabled();
        emerald = emeraldSetting.isEnabled();
        gold = goldSetting.isEnabled();
        ancientDebris = ancientDebrisSetting.isEnabled();
        redstone = redstoneSetting.isEnabled();
        lapis = lapisSetting.isEnabled();
        iron = ironSetting.isEnabled();
    }

    public Map<String, Boolean> getOptions() {
        syncFieldsFromSettings();
        syncFromFields();
        return options;
    }

    public void toggleOption(String key) {
        if (key == null) return;
        switch (key) {
            case "ThroughWalls" -> throughWallsSetting.toggleBool();
            case "TracerLines" -> tracerLinesSetting.toggleBool();
            case "Diamond" -> diamondSetting.toggleBool();
            case "Emerald" -> emeraldSetting.toggleBool();
            case "Gold" -> goldSetting.toggleBool();
            case "AncientDebris" -> ancientDebrisSetting.toggleBool();
            case "Redstone" -> redstoneSetting.toggleBool();
            case "Lapis" -> lapisSetting.toggleBool();
            case "Iron" -> ironSetting.toggleBool();
            default -> { return; }
        }
        syncFieldsFromSettings();
        syncFromFields();
        scanRequested = true;
    }

    private void syncFromFields() {
        options.put("ThroughWalls", throughWalls);
        options.put("TracerLines", tracerLines);
        options.put("Diamond", diamond);
        options.put("Emerald", emerald);
        options.put("Gold", gold);
        options.put("AncientDebris", ancientDebris);
        options.put("Redstone", redstone);
        options.put("Lapis", lapis);
        options.put("Iron", iron);
    }

    @Override
    public void onEnable() {
        scanRequested = true;
        scanActive = false;
        scanResults.clear();
        foundOres.clear();
        lastOrigin = null;
    }

    @Override
    public void onDisable() {
        scanActive = false;
        scanRequested = false;
        scanResults.clear();
        foundOres.clear();
        lastOrigin = null;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;

        syncFieldsFromSettings();
        syncFromFields();

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) {
            scanActive = false;
            foundOres.clear();
            lastOrigin = null;
            return;
        }

        BlockPos current = mc.player.getBlockPos();
        long now = System.currentTimeMillis();
        boolean movedEnough = lastOrigin == null || current.getSquaredDistance(lastOrigin) >= 16.0;

        if (!scanActive && (scanRequested || movedEnough || now - lastScanMs >= SCAN_INTERVAL_MS)) {
            beginScan(mc, current, now);
        }
        if (scanActive) processScanBatch(mc);
    }

    private void beginScan(MinecraftClient mc, BlockPos origin, long now) {
        scanOrigin = origin.toImmutable();
        lastOrigin = scanOrigin;
        minX = origin.getX() - RADIUS_XZ;
        maxX = origin.getX() + RADIUS_XZ;
        minY = Math.max(mc.world.getBottomY(), origin.getY() - RADIUS_Y);
        maxY = Math.min(mc.world.getTopY() - 1, origin.getY() + RADIUS_Y);
        minZ = origin.getZ() - RADIUS_XZ;
        maxZ = origin.getZ() + RADIUS_XZ;
        scanX = minX;
        scanY = minY;
        scanZ = minZ;
        scanResults.clear();
        scanActive = true;
        scanRequested = false;
        lastScanMs = now;
    }

    private void processScanBatch(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) {
            scanActive = false;
            scanResults.clear();
            return;
        }

        BlockPos.Mutable pos = new BlockPos.Mutable();
        int checked = 0;
        while (scanActive && checked < CHECKS_PER_TICK) {
            pos.set(scanX, scanY, scanZ);
            Block block = mc.world.getBlockState(pos).getBlock();
            if (isTargetOre(block)) {
                scanResults.add(pos.toImmutable());
                if (scanResults.size() >= MAX_ORES) {
                    scanActive = false;
                }
            }
            advanceCursor();
            checked++;
        }

        if (!scanActive) {
            foundOres.clear();
            foundOres.addAll(scanResults);
            scanResults.clear();
        }
    }

    private void advanceCursor() {
        scanZ++;
        if (scanZ > maxZ) {
            scanZ = minZ;
            scanY++;
            if (scanY > maxY) {
                scanY = minY;
                scanX++;
                if (scanX > maxX) scanActive = false;
            }
        }
    }

    public boolean isTargetOre(Block block) {
        if (block == null) return false;
        if (diamond && (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE || block == Blocks.DIAMOND_BLOCK)) return true;
        if (emerald && (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE || block == Blocks.EMERALD_BLOCK)) return true;
        if (gold && (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE || block == Blocks.GOLD_BLOCK)) return true;
        if (ancientDebris && block == Blocks.ANCIENT_DEBRIS) return true;
        if (redstone && (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE || block == Blocks.REDSTONE_BLOCK)) return true;
        if (lapis && (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE || block == Blocks.LAPIS_BLOCK)) return true;
        if (iron && (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE || block == Blocks.IRON_BLOCK)) return true;
        return false;
    }

    public List<BlockPos> getFoundOres() {
        return isEnabled() ? foundOres : Collections.emptyList();
    }
}
