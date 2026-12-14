package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.text.Text;
import net.minecraft.util.math.ChunkPos;

/**
 * Reports the chunk and region coordinates as the player explores.
 * It does not claim to scan unloaded chunks or recover world-generation data.
 */
public class ChunkFinder extends Module {
    private final Setting chatReport = addAndReturn(Setting.bool("ChatReport", true));
    private final Setting regionCoords = addAndReturn(Setting.bool("RegionCoords", true));

    private int lastChunkX = Integer.MIN_VALUE;
    private int lastChunkZ = Integer.MIN_VALUE;

    public ChunkFinder() {
        super("ChunkFinder", "Reports current chunk and region coordinates while exploring", Category.MISC);
        setVietnamese("Tìm tọa độ Chunk", "Thông báo tọa độ chunk và region khi bạn di chuyển sang chunk mới");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onEnable() {
        lastChunkX = Integer.MIN_VALUE;
        lastChunkZ = Integer.MIN_VALUE;
        reportCurrentChunk();
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null) return;
        ChunkPos chunk = mc.player.getChunkPos();
        if (chunk.x != lastChunkX || chunk.z != lastChunkZ) {
            reportCurrentChunk();
        }
    }

    private void reportCurrentChunk() {
        if (mc == null || mc.player == null || mc.world == null) return;
        ChunkPos chunk = mc.player.getChunkPos();
        lastChunkX = chunk.x;
        lastChunkZ = chunk.z;

        String message = "Chunk: " + chunk.x + ", " + chunk.z
            + " | Block: " + mc.player.getBlockX() + ", " + mc.player.getBlockZ();
        if (regionCoords.isEnabled()) {
            int regionX = Math.floorDiv(chunk.x, 32);
            int regionZ = Math.floorDiv(chunk.z, 32);
            int localX = Math.floorMod(chunk.x, 32);
            int localZ = Math.floorMod(chunk.z, 32);
            message += " | Region: " + regionX + ", " + regionZ
                + " (" + localX + ", " + localZ + ")";
        }
        if (chatReport.isEnabled()) {
            mc.player.sendMessage(Text.literal("§b[ChunkFinder] §f" + message), false);
        }
    }
}
