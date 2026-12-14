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

public class BaseFinder extends Module {
    private final Setting scanRadiusSetting = addAndReturn(Setting.number("ScanRadius", 24, 8, 64, 8));
    private static final int RADIUS_Y = 16;
    private static final int MAX_TARGETS = 500;
    private static final long SCAN_INTERVAL_MS = 1200L;

    public boolean tracerLines = true;

    private final List<BlockPos> foundBlocks = new ArrayList<>();
    private long lastScanMs = 0L;
    private BlockPos lastOrigin = null;

    public BaseFinder() {
        super("BaseFinder", "Scans nearby storage and utility blocks that may indicate a player base", Category.MISC);
        addSetting(Setting.bool("TracerLines", true));
        setVietnamese("Tìm căn cứ", "Quét rương, thùng, shulker và khối tiện ích quanh người chơi");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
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

    public boolean shouldRenderTracers() {
        Setting setting = getSetting("TracerLines");
        return setting == null ? tracerLines : setting.isEnabled();
    }

    public List<BlockPos> getFoundBlocks() {
        if (!isEnabled()) return Collections.emptyList();
        rescanIfNeeded(false);
        return Collections.unmodifiableList(foundBlocks);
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

        int radius = Math.max(8, Math.min(64, scanRadiusSetting.getValue()));
        int minX = origin.getX() - radius;
        int maxX = origin.getX() + radius;
        int minY = Math.max(mc.world.getBottomY(), origin.getY() - RADIUS_Y);
        int maxY = Math.min(mc.world.getTopY() - 1, origin.getY() + RADIUS_Y);
        int minZ = origin.getZ() - radius;
        int maxZ = origin.getZ() + radius;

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
