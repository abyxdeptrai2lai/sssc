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

public class Xray extends Module {
    private static volatile Xray INSTANCE;
    private static final int RADIUS_XZ = 14;
    private static final int RADIUS_Y = 10;
    private static final int MAX_ORES = 450;
    private static final long SCAN_INTERVAL_MS = 160L;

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
    private long lastScanMs = 0L;
    private BlockPos lastOrigin = null;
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

    public Map<String, Boolean> getOptions() {
        syncFromFields();
        return options;
    }

    public void toggleOption(String key) {
        if (key == null) return;
        switch (key) {
            case "ThroughWalls" -> throughWalls = !throughWalls;
            case "TracerLines" -> tracerLines = !tracerLines;
            case "Diamond" -> diamond = !diamond;
            case "Emerald" -> emerald = !emerald;
            case "Gold" -> gold = !gold;
            case "AncientDebris" -> ancientDebris = !ancientDebris;
            case "Redstone" -> redstone = !redstone;
            case "Lapis" -> lapis = !lapis;
            case "Iron" -> iron = !iron;
            default -> {}
        }
        syncFromFields();
        lastScanMs = 0L;
        rescanIfNeeded(true);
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
        lastScanMs = 0L;
        lastOrigin = null;
        foundOres.clear();
        rescanIfNeeded(true);
    }

    @Override
    public void onDisable() {
        foundOres.clear();
        lastOrigin = null;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        syncFieldsFromSettings();
        syncFromFields();
        rescanIfNeeded(false);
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
        if (!isEnabled()) return Collections.emptyList();
        rescanIfNeeded(false);
        return foundOres;
    }

    private void rescanIfNeeded(boolean force) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) {
            foundOres.clear();
            return;
        }

        BlockPos origin = mc.player.getBlockPos();
        long now = System.currentTimeMillis();
        boolean moved = lastOrigin == null || origin.getSquaredDistance(lastOrigin) >= 2.0;

        if (!force && !moved && (now - lastScanMs) < SCAN_INTERVAL_MS) {
            return;
        }

        lastScanMs = now;
        lastOrigin = origin;

        List<BlockPos> next = new ArrayList<>(256);
        BlockPos.Mutable pos = new BlockPos.Mutable();

        int minX = origin.getX() - RADIUS_XZ;
        int maxX = origin.getX() + RADIUS_XZ;
        int minY = Math.max(mc.world.getBottomY(), origin.getY() - RADIUS_Y);
        int maxY = Math.min(mc.world.getTopY() - 1, origin.getY() + RADIUS_Y);
        int minZ = origin.getZ() - RADIUS_XZ;
        int maxZ = origin.getZ() + RADIUS_XZ;

        outer:
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    Block block = mc.world.getBlockState(pos).getBlock();
                    if (isTargetOre(block)) {
                        next.add(pos.toImmutable());
                        if (next.size() >= MAX_ORES) {
                            break outer;
                        }
                    }
                }
            }
        }

        foundOres.clear();
        foundOres.addAll(next);
    }
}
