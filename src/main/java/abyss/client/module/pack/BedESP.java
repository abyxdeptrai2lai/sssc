package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;

public class BedESP extends Module {
    private static final int MAX_BEDS = 512;
    private static final int CHECKS_PER_TICK = 3000;
    private static final long RESCAN_INTERVAL_MS = 2500L;

    private final Setting bedRange = addAndReturn(Setting.number("BedRange", 48, 8, 192, 8));
    private final Setting showDistance = addAndReturn(Setting.bool("ShowDistance", true));
    private final Setting tracersToBed = addAndReturn(Setting.bool("TracersToBed", false));
    private final Setting maxBedDist = addAndReturn(Setting.number("MaxBedDist", 64, 16, 256, 16));
    private final Setting scanHeight = addAndReturn(Setting.number("ScanHeight", 48, 16, 128, 16));

    private final List<BlockPos> foundBeds = new ArrayList<>();
    private final List<BlockPos> scanResults = new ArrayList<>();
    private BlockPos lastOrigin;
    private long lastScanMs;
    private boolean scanRequested = true;
    private boolean scanning;
    private int minX, maxX, minY, maxY, minZ, maxZ;
    private int scanX, scanY, scanZ;

    public BedESP() {
        super("BedESP", "Find and outline beds in nearby loaded world data", Category.ESP);
        setVietnamese("ESP giường", "Quét giường trong khu vực gần và vẽ khung nhận diện");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public boolean showDistance() { return showDistance.isEnabled(); }
    public boolean tracersToBed() { return tracersToBed.isEnabled(); }

    public List<BlockPos> getFoundBeds() {
        return isEnabled() ? Collections.unmodifiableList(foundBeds) : Collections.emptyList();
    }

    @Override
    public void onEnable() {
        scanRequested = true;
        scanning = false;
        foundBeds.clear();
        scanResults.clear();
        lastOrigin = null;
    }

    @Override
    public void onDisable() {
        scanning = false;
        scanRequested = false;
        foundBeds.clear();
        scanResults.clear();
        lastOrigin = null;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!isEnabled() || client == null || client.player == null || client.world == null) {
            scanning = false;
            foundBeds.clear();
            return;
        }

        BlockPos origin = client.player.getBlockPos();
        long now = System.currentTimeMillis();
        boolean moved = lastOrigin == null || origin.getSquaredDistance(lastOrigin) >= 16.0;
        if (!scanning && (scanRequested || moved || now - lastScanMs >= RESCAN_INTERVAL_MS)) {
            beginScan(client, origin, now);
        }
        if (scanning) processBatch(client);
    }

    private void beginScan(MinecraftClient client, BlockPos origin, long now) {
        lastOrigin = origin.toImmutable();
        int range = Math.min(bedRange.getValue(), maxBedDist.getValue());
        int height = scanHeight.getValue();
        minX = origin.getX() - range;
        maxX = origin.getX() + range;
        minY = Math.max(client.world.getBottomY(), origin.getY() - height);
        maxY = Math.min(client.world.getTopY() - 1, origin.getY() + height);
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

    private void processBatch(MinecraftClient client) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        int checked = 0;
        while (scanning && checked < CHECKS_PER_TICK) {
            pos.set(scanX, scanY, scanZ);
            BlockState state = client.world.getBlockState(pos);
            if (state.isIn(BlockTags.BEDS)) {
                scanResults.add(pos.toImmutable());
                if (scanResults.size() >= MAX_BEDS) scanning = false;
            }
            advanceCursor();
            checked++;
        }

        if (!scanning) {
            foundBeds.clear();
            foundBeds.addAll(scanResults);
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
                if (scanX > maxX) scanning = false;
            }
        }
    }
}
