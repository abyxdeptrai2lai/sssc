package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

/**
 * Collects reproducible world-generation clues from loaded client world data.
 * This is a clue collector, not a full seed-recovery solver.
 */
public class SeedCracker extends Module {
    private final Setting scanRadiusSetting = addAndReturn(Setting.number("ScanRadius", 48, 16, 128, 16));
    private final Setting structuresSetting = addAndReturn(Setting.bool("StructureClues", true));
    private final Setting biomeHintsSetting = addAndReturn(Setting.bool("BiomeSamples", true));
    private final Setting chatReportSetting = addAndReturn(Setting.bool("ChatReport", true));
    private final Setting reportIntervalSetting = addAndReturn(Setting.number("ScanIntervalTicks", 60, 20, 200, 20));

    private final Set<String> seenClues = new HashSet<>();
    private int ticks;

    public SeedCracker() {
        super("SeedCracker", "Collects biome and structure clues for later seed analysis", Category.EXPLOIT);
        setVietnamese("Dò manh mối seed", "Ghi lại biome và dấu hiệu công trình để phân tích seed");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onEnable() {
        seenClues.clear();
        ticks = 0;
        report("Đã bật. Đang thu thập dữ liệu thế giới...");
        scanClues();
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) return;
        int interval = Math.max(20, reportIntervalSetting.getValue());
        if (++ticks >= interval) {
            ticks = 0;
            scanClues();
        }
    }

    @Override
    protected void onDisable() {
        report("Đã tắt. Tổng manh mối: " + seenClues.size());
    }

    private void scanClues() {
        if (mc == null || mc.player == null || mc.world == null) return;

        BlockPos origin = mc.player.getBlockPos();
        int radius = Math.max(16, Math.min(128, scanRadiusSetting.getValue()));
        int before = seenClues.size();

        if (biomeHintsSetting.isEnabled()) {
            collectBiomeSamples(origin, radius);
        }
        if (structuresSetting.isEnabled()) {
            collectStructureClues(origin, radius);
        }

        int added = seenClues.size() - before;
        if (added > 0) {
            report("+" + added + " manh mối mới | Tổng: " + seenClues.size());
        }
    }

    private void collectBiomeSamples(BlockPos origin, int radius) {
        int step = 32;
        for (int dx = -radius; dx <= radius; dx += step) {
            for (int dz = -radius; dz <= radius; dz += step) {
                BlockPos sample = new BlockPos(origin.getX() + dx, origin.getY(), origin.getZ() + dz);
                RegistryEntry<Biome> biome = mc.world.getBiome(sample);
                String id = biome.getIdAsString();
                String clue = "BIOME " + id + " @ " + sample.getX() + ", " + sample.getZ();
                if (seenClues.add(clue)) {
                    report(clue);
                }
            }
        }
    }

    private void collectStructureClues(BlockPos origin, int radius) {
        int bottom = mc.world.getBottomY();
        int top = mc.world.getTopY() - 1;
        int minY = Math.max(bottom, origin.getY() - 24);
        int maxY = Math.min(top, origin.getY() + 32);

        // Coarse grid keeps scans lightweight; clues are reported with exact block coordinates.
        for (int dx = -radius; dx <= radius; dx += 4) {
            for (int dz = -radius; dz <= radius; dz += 4) {
                for (int y = minY; y <= maxY; y += 4) {
                    BlockPos pos = new BlockPos(origin.getX() + dx, y, origin.getZ() + dz);
                    Block block = mc.world.getBlockState(pos).getBlock();
                    String clue = classifyBlockClue(block, pos);
                    if (clue != null) {
                        String entry = clue + " @ " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
                        if (seenClues.add(entry)) report(entry);
                    }
                }
            }
        }
    }

    private String classifyBlockClue(Block block, BlockPos pos) {
        if (block == Blocks.END_PORTAL_FRAME) return "STRONGHOLD_PORTAL_FRAME";
        if (block == Blocks.SUSPICIOUS_SAND) return "SUSPICIOUS_SAND_ARCHAEOLOGY_CLUE";
        if (block == Blocks.SUSPICIOUS_GRAVEL) return "SUSPICIOUS_GRAVEL_ARCHAEOLOGY_CLUE";
        if (block == Blocks.SCULK_CATALYST || block == Blocks.SCULK_SHRIEKER) {
            return "DEEP_DARK_SCULK_CLUE";
        }
        if (block == Blocks.CHISELED_SANDSTONE
            && mc.world.getBlockState(pos.down()).isOf(Blocks.SANDSTONE)) {
            return "DESERT_TEMPLE_DECORATION_CLUE";
        }
        if (block == Blocks.MOSSY_COBBLESTONE
            && (mc.world.getBlockState(pos.up()).isOf(Blocks.TRIPWIRE_HOOK)
                || mc.world.getBlockState(pos.up()).isOf(Blocks.DISPENSER))) {
            return "JUNGLE_TEMPLE_TRAP_CLUE";
        }
        return null;
    }

    private void report(String message) {
        if (chatReportSetting.isEnabled() && mc != null && mc.player != null) {
            mc.player.sendMessage(Text.literal("§b[SeedCracker] §f" + message), false);
        }
    }

    public Set<String> getFoundClues() {
        return Set.copyOf(seenClues);
    }

    public int getClueCount() {
        return seenClues.size();
    }
}
