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

/** Incremental Xray scan; block lookups are spread across client ticks. */
public class Xray extends Module {
    private static volatile Xray INSTANCE;
    private static final long SCAN_INTERVAL_MS = 1500L;

    public boolean throughWalls = true;
    public boolean tracerLines = false;
    public boolean coalOre = true;
    public boolean iron = true;
    public boolean gold = true;
    public boolean diamond = true;
    public boolean emerald = true;
    public boolean lapis = true;
    public boolean redstone = true;
    public boolean copperOre = false;
    public boolean quartzAndDebris = true;
    public boolean chests = true;
    public boolean spawners = true;

    private final Map<String, Boolean> options = new LinkedHashMap<>();
    private final List<BlockPos> foundOres = new ArrayList<>();
    private final List<BlockPos> scanResults = new ArrayList<>(256);

    private long lastScanMs;
    private BlockPos lastOrigin;
    private boolean scanActive;
    private boolean scanRequested = true;
    private int minX, maxX, minY, maxY, minZ, maxZ;
    private int scanX, scanY, scanZ;

    private final Setting throughWallsSetting = addAndReturn(Setting.bool("ThroughWalls", true));
    private final Setting tracerLinesSetting = addAndReturn(Setting.bool("TracerLines", false));
    private final Setting coalOreSetting = addAndReturn(Setting.bool("CoalOre", true));
    private final Setting ironSetting = addAndReturn(Setting.bool("IronOre", true));
    private final Setting goldSetting = addAndReturn(Setting.bool("GoldOre", true));
    private final Setting diamondSetting = addAndReturn(Setting.bool("DiamondOre", true));
    private final Setting emeraldSetting = addAndReturn(Setting.bool("EmeraldOre", true));
    private final Setting lapisSetting = addAndReturn(Setting.bool("LapisOre", true));
    private final Setting redstoneSetting = addAndReturn(Setting.bool("RedstoneOre", true));
    private final Setting copperOreSetting = addAndReturn(Setting.bool("CopperOre", false));
    private final Setting quartzAndDebrisSetting = addAndReturn(Setting.bool("QuartzAndDebris", true));
    private final Setting chestsSetting = addAndReturn(Setting.bool("Chests", true));
    private final Setting spawnersSetting = addAndReturn(Setting.bool("Spawners", true));
    private final Setting scanRadiusSetting = addAndReturn(Setting.number("ScanRadius", 32, 16, 64, 8));
    private final Setting scanHeightSetting = addAndReturn(Setting.number("ScanHeight", 24, 16, 64, 8));
    private final Setting maxOresSetting = addAndReturn(Setting.number("MaxOres", 1500, 450, 5000, 250));
    private final Setting checksPerTickSetting = addAndReturn(Setting.number("ChecksPerTick", 1000, 400, 3000, 200));
    private int lastFilterSignature = Integer.MIN_VALUE;

    public Xray() {
        super("Xray", "Xray with per-ore filters, chest and spawner visibility", Category.ESP);
        INSTANCE = this;
        syncFieldsFromSettings();
        syncFromFields();
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public static Xray getInstance() {
        return INSTANCE;
    }

    public static boolean shouldHide(net.minecraft.block.BlockState state) {
        Xray x = INSTANCE;
        if (x == null || !x.isEnabled() || state == null || state.isAir() || !x.throughWalls) return false;

        Block block = state.getBlock();
        // Keep only selected ores and configured containers visible. Hide every other
        // block model (including leaves, logs, plants and terrain) so Xray is consistent.
        if (x.isTargetOre(block)) return false;
        if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) return !x.chests;
        if (block == Blocks.SPAWNER) return !x.spawners;
        return true;
    }

    private static boolean isAnyOreBlock(Block block) {
        return block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE
            || block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE
            || block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE
            || block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE
            || block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE
            || block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE
            || block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE
            || block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE
            || block == Blocks.NETHER_QUARTZ_ORE || block == Blocks.ANCIENT_DEBRIS;
    }

    private int filterSignature() {
        int bits = 0;
        if (throughWalls) bits |= 1;
        if (coalOre) bits |= 1 << 1;
        if (iron) bits |= 1 << 2;
        if (gold) bits |= 1 << 3;
        if (diamond) bits |= 1 << 4;
        if (emerald) bits |= 1 << 5;
        if (lapis) bits |= 1 << 6;
        if (redstone) bits |= 1 << 7;
        if (copperOre) bits |= 1 << 8;
        if (quartzAndDebris) bits |= 1 << 9;
        if (chests) bits |= 1 << 10;
        if (spawners) bits |= 1 << 11;
        return bits;
    }

    private void syncFieldsFromSettings() {
        throughWalls = throughWallsSetting.isEnabled();
        tracerLines = tracerLinesSetting.isEnabled();
        coalOre = coalOreSetting.isEnabled();
        iron = ironSetting.isEnabled();
        gold = goldSetting.isEnabled();
        diamond = diamondSetting.isEnabled();
        emerald = emeraldSetting.isEnabled();
        lapis = lapisSetting.isEnabled();
        redstone = redstoneSetting.isEnabled();
        copperOre = copperOreSetting.isEnabled();
        quartzAndDebris = quartzAndDebrisSetting.isEnabled();
        chests = chestsSetting.isEnabled();
        spawners = spawnersSetting.isEnabled();
    }

    private void syncFromFields() {
        options.put("ThroughWalls", throughWalls);
        options.put("TracerLines", tracerLines);
        options.put("CoalOre", coalOre);
        options.put("IronOre", iron);
        options.put("GoldOre", gold);
        options.put("DiamondOre", diamond);
        options.put("EmeraldOre", emerald);
        options.put("LapisOre", lapis);
        options.put("RedstoneOre", redstone);
        options.put("CopperOre", copperOre);
        options.put("QuartzAndDebris", quartzAndDebris);
        options.put("Chests", chests);
        options.put("Spawners", spawners);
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
            case "CoalOre" -> coalOreSetting.toggleBool();
            case "IronOre" -> ironSetting.toggleBool();
            case "GoldOre" -> goldSetting.toggleBool();
            case "DiamondOre" -> diamondSetting.toggleBool();
            case "EmeraldOre" -> emeraldSetting.toggleBool();
            case "LapisOre" -> lapisSetting.toggleBool();
            case "RedstoneOre" -> redstoneSetting.toggleBool();
            case "CopperOre" -> copperOreSetting.toggleBool();
            case "QuartzAndDebris" -> quartzAndDebrisSetting.toggleBool();
            case "Chests" -> chestsSetting.toggleBool();
            case "Spawners" -> spawnersSetting.toggleBool();
            default -> { return; }
        }
        syncFieldsFromSettings();
        syncFromFields();
        scanRequested = true;
    }

    private void refreshChunkMeshes() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.worldRenderer != null) {
            // BlockRenderManagerMixin filters blocks while chunk meshes are rebuilt.
            // Force a terrain rebuild whenever Xray changes state so already-loaded
            // chunks do not keep their old, fully-rendered meshes.
            mc.worldRenderer.scheduleTerrainUpdate();
        }
    }

    @Override
    public void onEnable() {
        scanRequested = true;
        scanActive = false;
        scanResults.clear();
        foundOres.clear();
        lastOrigin = null;
        refreshChunkMeshes();
    }

    @Override
    public void onDisable() {
        scanActive = false;
        scanRequested = false;
        scanResults.clear();
        foundOres.clear();
        lastOrigin = null;
        refreshChunkMeshes();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        syncFieldsFromSettings();
        syncFromFields();
        int filterSignature = filterSignature();
        if (filterSignature != lastFilterSignature) {
            lastFilterSignature = filterSignature;
            scanRequested = true;
            refreshChunkMeshes();
        }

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
        lastOrigin = origin.toImmutable();
        int horizontalRadius = scanRadiusSetting.getValue();
        int verticalRadius = scanHeightSetting.getValue();
        minX = origin.getX() - horizontalRadius;
        maxX = origin.getX() + horizontalRadius;
        minY = Math.max(mc.world.getBottomY(), origin.getY() - verticalRadius);
        maxY = Math.min(mc.world.getTopY() - 1, origin.getY() + verticalRadius);
        minZ = origin.getZ() - horizontalRadius;
        maxZ = origin.getZ() + horizontalRadius;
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
        while (scanActive && checked < checksPerTickSetting.getValue()) {
            pos.set(scanX, scanY, scanZ);
            Block block = mc.world.getBlockState(pos).getBlock();
            if (isTargetOre(block)) {
                scanResults.add(pos.toImmutable());
                if (scanResults.size() >= maxOresSetting.getValue()) scanActive = false;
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
        if (coalOre && (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE)) return true;
        if (iron && (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE)) return true;
        if (gold && (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE)) return true;
        if (diamond && (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE)) return true;
        if (emerald && (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE)) return true;
        if (lapis && (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE)) return true;
        if (redstone && (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE)) return true;
        if (copperOre && (block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE)) return true;
        if (quartzAndDebris && (block == Blocks.NETHER_QUARTZ_ORE || block == Blocks.ANCIENT_DEBRIS)) return true;
        return false;
    }

    public List<BlockPos> getFoundOres() {
        return isEnabled() ? foundOres : Collections.emptyList();
    }
}
