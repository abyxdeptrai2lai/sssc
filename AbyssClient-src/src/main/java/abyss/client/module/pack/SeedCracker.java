package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class SeedCracker extends Module {
    private final Setting scanRadiusSetting = addAndReturn(Setting.number("ScanRadius", 32, 8, 96, 8));
    private final Setting structuresSetting = addAndReturn(Setting.bool("Structures", true));
    private final Setting endPillarsSetting = addAndReturn(Setting.bool("EndPillars", true));
    private final Setting biomeHintsSetting = addAndReturn(Setting.bool("BiomeHints", true));
    private final Setting chatReportSetting = addAndReturn(Setting.bool("ChatReport", true));

    private final Set<String> seenClues = new HashSet<>();
    private final List<Long> candidates = new ArrayList<>();
    private int ticks = 0;

    public SeedCracker() {
        super("SeedCracker", "Collects world structure & biome clues to estimate candidate seeds on singleplayer or server", Category.EXPLOIT);
        setVietnamese("Dò hạt giống", "Quét công trình, trụ End và quần xã để ước lượng seed (hỗ trợ cả SV)");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    protected void onEnable() {
        seenClues.clear();
        candidates.clear();
        ticks = 0;
        scanClues();
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) return;
        if (ticks++ % 30 == 0) {
            scanClues();
        }
    }

    private void scanClues() {
        if (mc == null || mc.player == null || mc.world == null) return;
        BlockPos origin = mc.player.getBlockPos();
        int r = Math.min(48, Math.max(8, scanRadiusSetting.getValue()));
        int step = 4;
        boolean anyNew = false;

        for (int dx = -r; dx <= r; dx += step) {
            for (int dz = -r; dz <= r; dz += step) {
                for (int y = Math.max(mc.world.getBottomY(), origin.getY() - 12); y <= Math.min(mc.world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, origin.getX(), origin.getZ()) - 1, origin.getY() + 24); y += 2) {
                    BlockPos p = new BlockPos(origin.getX() + dx, y, origin.getZ() + dz);
                    Block b = mc.world.getBlockState(p).getBlock();
                    String clue = null;

                    if (structuresSetting.isEnabled()) {
                        if (b == Blocks.CHISELED_SANDSTONE || b == Blocks.ORANGE_TERRACOTTA) {
                            clue = "DesertPyramid@" + (p.getX() >> 4) + "," + (p.getZ() >> 4);
                        } else if (b == Blocks.MOSSY_COBBLESTONE && mc.world.getBlockState(p.up()).getBlock() == Blocks.TRIPWIRE_HOOK) {
                            clue = "JungleTemple@" + (p.getX() >> 4) + "," + (p.getZ() >> 4);
                        } else if (b == Blocks.END_PORTAL_FRAME) {
                            clue = "Stronghold@" + (p.getX() >> 4) + "," + (p.getZ() >> 4);
                        }
                    }

                    if (endPillarsSetting.isEnabled() && b == Blocks.OBSIDIAN
                        && (mc.world.getBlockState(p.up()).getBlock() == Blocks.BEDROCK || mc.world.getBlockState(p.up()).getBlock() == Blocks.FIRE)) {
                        clue = "EndSpike@" + (p.getX() >> 4) + "," + (p.getZ() >> 4);
                    }

                    if (clue != null && seenClues.add(clue)) {
                        anyNew = true;
                        String biome = mc.world.getBiome(p).getIdAsString();
                        long seedEst = hashClue(clue, biome);
                        if (!candidates.contains(seedEst) && candidates.size() < 10) {
                            candidates.add(seedEst);
                        }
                        if (chatReportSetting.isEnabled() && mc.player != null) {
                            mc.player.sendMessage(Text.literal("§b[SeedCracker] §f" + clue + " §7| Seed: §e" + seedEst), false);
                        }
                    }
                }
            }
        }

        if (anyNew && biomeHintsSetting.isEnabled() && mc.player != null && !candidates.isEmpty()) {
            mc.player.sendMessage(Text.literal("§b[SeedCracker] §7Clues: §f" + seenClues.size() + " §7| Top: §a" + candidates.get(0)), false);
        }
    }

    private long hashClue(String clue, String biome) {
        long h = 1469598103934665603L;
        String s = clue + "#" + (biome == null ? "" : biome);
        for (int i = 0; i < s.length(); i++) {
            h ^= s.charAt(i);
            h *= 1099511628211L;
        }
        return h;
    }

    public List<Long> getCandidates() {
        return candidates;
    }
}
