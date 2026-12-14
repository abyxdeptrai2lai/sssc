package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/**
 * Collects visible world clues. It deliberately does not label hashes as world seeds:
 * actual seed recovery requires a dedicated biome/structure solver and sufficient inputs.
 */
public class SeedCracker extends Module {
    private final Setting scanRadiusSetting = addAndReturn(Setting.number("ScanRadius", 32, 8, 96, 8));
    private final Setting structuresSetting = addAndReturn(Setting.bool("Structures", true));
    private final Setting endPillarsSetting = addAndReturn(Setting.bool("EndPillars", true));
    private final Setting biomeHintsSetting = addAndReturn(Setting.bool("BiomeHints", true));
    private final Setting chatReportSetting = addAndReturn(Setting.bool("ChatReport", true));

    private final Set<String> seenClues = new HashSet<>();
    private int ticks = 0;

    public SeedCracker() {
        super("SeedCracker", "Collects structure and biome clues; does not fabricate world seeds", Category.EXPLOIT);
        setVietnamese("Dò manh mối seed", "Thu thập manh mối công trình và biome; chưa tự tính seed chính xác");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    protected void onEnable() {
        seenClues.clear();
        ticks = 0;
        scanClues();
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) return;
        if (ticks++ % 30 == 0) scanClues();
    }

    private void scanClues() {
        if (mc == null || mc.player == null || mc.world == null) return;
        BlockPos origin = mc.player.getBlockPos();
        int r = Math.min(96, Math.max(8, scanRadiusSetting.getValue()));
        boolean anyNew = false;

        for (int dx = -r; dx <= r; dx += 4) {
            for (int dz = -r; dz <= r; dz += 4) {
                for (int y = Math.max(mc.world.getBottomY(), origin.getY() - 12);
                     y <= Math.min(mc.world.getTopY() - 1, origin.getY() + 24); y += 2) {
                    BlockPos p = new BlockPos(origin.getX() + dx, y, origin.getZ() + dz);
                    Block b = mc.world.getBlockState(p).getBlock();
                    String clue = null;

                    if (structuresSetting.isEnabled()) {
                        if (b == Blocks.CHISELED_SANDSTONE || b == Blocks.ORANGE_TERRACOTTA) {
                            clue = "Desert structure clue";
                        } else if (b == Blocks.MOSSY_COBBLESTONE
                            && mc.world.getBlockState(p.up()).getBlock() == Blocks.TRIPWIRE_HOOK) {
                            clue = "Jungle temple clue";
                        } else if (b == Blocks.END_PORTAL_FRAME) {
                            clue = "Stronghold clue";
                        }
                    }

                    if (endPillarsSetting.isEnabled() && b == Blocks.OBSIDIAN
                        && (mc.world.getBlockState(p.up()).getBlock() == Blocks.BEDROCK
                            || mc.world.getBlockState(p.up()).getBlock() == Blocks.FIRE)) {
                        clue = "End pillar clue";
                    }

                    if (clue != null) {
                        String detail = clue + " @ " + (p.getX() >> 4) + ", " + (p.getZ() >> 4);
                        if (seenClues.add(detail)) {
                            anyNew = true;
                            if (chatReportSetting.isEnabled()) {
                                mc.player.sendMessage(Text.literal("§b[SeedCracker] §f" + detail), false);
                            }
                        }
                    }
                }
            }
        }

        if (anyNew && biomeHintsSetting.isEnabled()) {
            mc.player.sendMessage(Text.literal("§b[SeedCracker] §7Tổng manh mối đã thấy: §f" + seenClues.size()
                + " §7| Biome hiện tại: §a" + mc.world.getBiome(origin).getIdAsString()), false);
        }
    }

    public Set<String> getFoundClues() {
        return Set.copyOf(seenClues);
    }
}