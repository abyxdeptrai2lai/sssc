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
import net.minecraft.util.math.Direction;

public class HoleESP extends Module {
    private final Setting holeScan = addAndReturn(Setting.number("HoleScan", 10, 4, 32, 2));
    private final Setting safeOnly = addAndReturn(Setting.bool("SafeOnly", true));
    private final Setting bedrockHoles = addAndReturn(Setting.bool("BedrockHoles", true));
    private final Setting obsidianHoles = addAndReturn(Setting.bool("ObsidianHoles", true));
    private final Setting mixedHoles = addAndReturn(Setting.bool("MixedHoles", true));
    private final Setting doubleHoles = addAndReturn(Setting.bool("DoubleHoles", true));
    private final Setting holeRange = addAndReturn(Setting.number("HoleRange", 12, 4, 32, 2));

    private final Map<BlockPos, Integer> foundHoles = new LinkedHashMap<>();

    public HoleESP() {
        super("HoleESP", "Highlight safe bedrock and obsidian holes", Category.ESP);
        setVietnamese("ESP hố an toàn", "Tìm và đánh dấu hố Bedrock, Obsidian và hố hỗn hợp");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public List<BlockPos> getFoundHoles() {
        return isEnabled() ? Collections.unmodifiableList(new ArrayList<>(foundHoles.keySet())) : Collections.emptyList();
    }

    public int getHoleColor(BlockPos pos) {
        return foundHoles.getOrDefault(pos, 0xFF33DD77);
    }

    @Override
    public void onEnable() {
        foundHoles.clear();
    }

    @Override
    public void onDisable() {
        foundHoles.clear();
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            foundHoles.clear();
            return;
        }

        foundHoles.clear();
        int range = Math.min(holeScan.getValue(), holeRange.getValue());
        BlockPos center = mc.player.getBlockPos();
        for (int dx = -range; dx <= range; dx++) {
            for (int dz = -range; dz <= range; dz++) {
                BlockPos pos = center.add(dx, 0, dz);
                int color = classifyHole(pos);
                if (color != 0) foundHoles.put(pos.toImmutable(), color);
                if (foundHoles.size() >= 512) return;
            }
        }
    }

    private int classifyHole(BlockPos pos) {
        if (!mc.world.getBlockState(pos).isAir() || !mc.world.getBlockState(pos.up()).isAir()) return 0;
        Block floor = mc.world.getBlockState(pos.down()).getBlock();
        boolean floorBedrock = floor == Blocks.BEDROCK;
        boolean floorObsidian = floor == Blocks.OBSIDIAN;
        if (!floorBedrock && !floorObsidian) return 0;

        int bedrockWalls = 0;
        int obsidianWalls = 0;
        int solidWalls = 0;
        for (Direction direction : Direction.Type.HORIZONTAL) {
            Block wall = mc.world.getBlockState(pos.offset(direction)).getBlock();
            if (wall == Blocks.BEDROCK) { bedrockWalls++; solidWalls++; }
            else if (wall == Blocks.OBSIDIAN) { obsidianWalls++; solidWalls++; }
        }
        boolean allBedrock = floorBedrock && bedrockWalls == 4;
        boolean allObsidian = floorObsidian && obsidianWalls == 4;
        boolean mixed = mixedHoles.isEnabled()
            && (floorBedrock || floorObsidian)
            && solidWalls == 4
            && !(allBedrock || allObsidian);

        if (safeOnly.isEnabled() && solidWalls != 4) return doubleHoleColor(pos);
        if (allBedrock && bedrockHoles.isEnabled()) return 0xFF42E878;
        if (allObsidian && obsidianHoles.isEnabled()) return 0xFFB56CFF;
        if (mixed && (bedrockHoles.isEnabled() || obsidianHoles.isEnabled())) return 0xFF39D8E8;
        return doubleHoleColor(pos);
    }

    private int doubleHoleColor(BlockPos pos) {
        if (!doubleHoles.isEnabled()) return 0;
        for (Direction direction : new Direction[]{Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH}) {
            BlockPos other = pos.offset(direction);
            if (!isEmptyCell(pos) || !isEmptyCell(other)) continue;
            Block floorA = mc.world.getBlockState(pos.down()).getBlock();
            Block floorB = mc.world.getBlockState(other.down()).getBlock();
            if (!isHoleMaterial(floorA) || !isHoleMaterial(floorB)) continue;

            int bedrockWalls = 0;
            int obsidianWalls = 0;
            int solidWalls = 0;
            for (Direction side : Direction.Type.HORIZONTAL) {
                if (side == direction) continue;
                Block wall = mc.world.getBlockState(pos.offset(side)).getBlock();
                if (wall == Blocks.BEDROCK) { bedrockWalls++; solidWalls++; }
                else if (wall == Blocks.OBSIDIAN) { obsidianWalls++; solidWalls++; }
            }
            for (Direction side : Direction.Type.HORIZONTAL) {
                if (side == direction.getOpposite()) continue;
                Block wall = mc.world.getBlockState(other.offset(side)).getBlock();
                if (wall == Blocks.BEDROCK) { bedrockWalls++; solidWalls++; }
                else if (wall == Blocks.OBSIDIAN) { obsidianWalls++; solidWalls++; }
            }
            boolean allBedrock = floorA == Blocks.BEDROCK && floorB == Blocks.BEDROCK && bedrockWalls == 6;
            boolean allObsidian = floorA == Blocks.OBSIDIAN && floorB == Blocks.OBSIDIAN && obsidianWalls == 6;
            if (safeOnly.isEnabled() && solidWalls != 6) continue;
            if (allBedrock && bedrockHoles.isEnabled()) return 0xFF42E878;
            if (allObsidian && obsidianHoles.isEnabled()) return 0xFFB56CFF;
            if (mixedHoles.isEnabled() && solidWalls >= (safeOnly.isEnabled() ? 6 : 4)
                    && (bedrockHoles.isEnabled() || obsidianHoles.isEnabled())) return 0xFF39D8E8;
        }
        return 0;
    }

    private boolean isEmptyCell(BlockPos pos) {
        return mc.world.getBlockState(pos).isAir() && mc.world.getBlockState(pos.up()).isAir();
    }

    private boolean isHoleMaterial(Block block) {
        return block == Blocks.BEDROCK || block == Blocks.OBSIDIAN;
    }

}
