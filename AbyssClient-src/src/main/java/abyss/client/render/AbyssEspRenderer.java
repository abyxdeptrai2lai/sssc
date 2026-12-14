package abyss.client.render;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.module.pack.BaseFinder;
import abyss.client.module.pack.BlockESP;
import abyss.client.module.pack.CrystalESP;
import abyss.client.module.pack.PlayerESP;
import abyss.client.module.pack.MobESP;
import abyss.client.module.pack.ItemESP;
import abyss.client.module.pack.ChestESP;
import abyss.client.module.pack.ShulkerESP;
import abyss.client.module.pack.SpawnerESP;
import abyss.client.module.pack.Tracers;
import abyss.client.module.pack.Xray;
import abyss.client.ui.Setting;
import net.minecraft.entity.passive.PassiveEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class AbyssEspRenderer {
    private static final int MAX_RENDER_ORES = 450;
    private static final int MAX_RENDER_BASE = 250;

    public static void renderAll(MinecraftClient mc, float tickDelta, Matrix4f worldViewMatrix) {
        if (mc == null || mc.player == null || mc.world == null || mc.gameRenderer == null) return;
        ModuleManager mm = ModuleManager.getInstance();
        if (mm == null) return;

        Xray xray = null;
        BaseFinder baseFinder = null;
        PlayerESP playerEspModule = null;
        CrystalESP crystalEspModule = null;
        Tracers tracersModule = null;
        MobESP mobEspModule = null;
        ItemESP itemEspModule = null;
        ChestESP chestEspModule = null;
        ShulkerESP shulkerEspModule = null;
        SpawnerESP spawnerEspModule = null;
        BlockESP blockEspModule = null;

        for (Module m : mm.getModules()) {
            if (m == null || !m.isEnabled()) continue;
            if (m instanceof Xray x) xray = x;
            else if (m instanceof BaseFinder bf) baseFinder = bf;
            else if (m instanceof PlayerESP p) playerEspModule = p;
            else if (m instanceof CrystalESP c) crystalEspModule = c;
            else if (m instanceof Tracers t) tracersModule = t;
            else if (m instanceof MobESP mob) mobEspModule = mob;
            else if (m instanceof ItemESP item) itemEspModule = item;
            else if (m instanceof ChestESP chest) chestEspModule = chest;
            else if (m instanceof ShulkerESP shulker) shulkerEspModule = shulker;
            else if (m instanceof SpawnerESP spawner) spawnerEspModule = spawner;
            else if (m instanceof BlockESP blockEsp) blockEspModule = blockEsp;
        }

        boolean playerEspOn = playerEspModule != null;
        boolean crystalEspOn = crystalEspModule != null;
        boolean tracersOn = tracersModule != null;
        boolean mobEspOn = mobEspModule != null;
        boolean itemEspOn = itemEspModule != null;
        boolean chestEspOn = chestEspModule != null;
        boolean shulkerEspOn = shulkerEspModule != null;
        boolean spawnerEspOn = spawnerEspModule != null;
        boolean blockEspOn = blockEspModule != null;
        if (xray == null && baseFinder == null && !playerEspOn && !crystalEspOn && !tracersOn && !mobEspOn && !itemEspOn && !chestEspOn && !shulkerEspOn && !spawnerEspOn && !blockEspOn) return;

        Camera camera = mc.gameRenderer.getCamera();
        if (camera == null) return;
        Vec3d camPos = camera.getPos();

        // Use the exact view matrix supplied by WorldRenderer. A translation-only
        // matrix drops camera rotation and makes ESP appear only in some view directions.
        // WorldRenderer supplies the camera position/orientation matrix. The custom
        // vertex buffers use absolute world coordinates, so apply camera translation
        // once here before transforming all ESP/Xray vertices.
        Matrix4f mat = worldViewMatrix == null ? new Matrix4f() : new Matrix4f(worldViewMatrix);
        mat.translate((float) -camPos.x, (float) -camPos.y, (float) -camPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        boolean disableDepth = (xray != null && xray.throughWalls) || baseFinder != null || playerEspOn || crystalEspOn || tracersOn || mobEspOn || itemEspOn || chestEspOn || shulkerEspOn || spawnerEspOn;
        if (disableDepth) {
            RenderSystem.disableDepthTest();
        } else {
            RenderSystem.enableDepthTest();
        }
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Tessellator tess = Tessellator.getInstance();
        org.joml.Vector3f cameraForward = new org.joml.Vector3f(0.0f, 0.0f, -1.0f).rotate(camera.getRotation()).normalize();
        Vec3d viewDirection = new Vec3d(cameraForward.x, cameraForward.y, cameraForward.z).normalize();
        // Start beyond the near plane along the camera's actual forward vector.
        // This keeps tracer origins aligned with the screen crosshair.
        Vec3d rayOrigin = camPos.add(viewDirection.multiply(0.75));

        if (xray != null) {
            List<BlockPos> ores = xray.getFoundOres();
            if (ores != null && !ores.isEmpty()) {
                int count = Math.min(ores.size(), MAX_RENDER_ORES);

                BufferBuilder fillBuf = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
                for (int i = 0; i < count; i++) {
                    BlockPos pos = ores.get(i);
                    Block block = mc.world.getBlockState(pos).getBlock();
                    if (!xray.isTargetOre(block)) continue;
                    float[] rgb = oreColor(block);
                    addBoxQuads(fillBuf, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, rgb[0], rgb[1], rgb[2], 0.34f);
                }
                try { BufferRenderer.drawWithGlobalProgram(fillBuf.end()); } catch (Exception ignored) {}

                RenderSystem.lineWidth(2.2f);
                BufferBuilder lineBuf = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
                int tracerStride = Math.max(1, (count + 11) / 12);
                int tracedOres = 0;
                for (int i = 0; i < count; i++) {
                    BlockPos pos = ores.get(i);
                    Block block = mc.world.getBlockState(pos).getBlock();
                    if (!xray.isTargetOre(block)) continue;
                    float[] rgb = oreColor(block);
                    addBoxLines(lineBuf, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, rgb[0], rgb[1], rgb[2], 1.0f);

                    if (xray.tracerLines && tracedOres < 12 && i % tracerStride == 0) {
                        addLine(lineBuf, mat,
                            (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                            rgb[0], rgb[1], rgb[2], 0.85f);
                        tracedOres++;
                    }
                }
                try { BufferRenderer.drawWithGlobalProgram(lineBuf.end()); } catch (Exception ignored) {}
            }
        }

        if (blockEspOn) {
            List<BlockPos> selectedBlocks = blockEspModule.getFoundBlocks();
            if (selectedBlocks != null && !selectedBlocks.isEmpty()) {
                BufferBuilder selectedLines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
                for (BlockPos pos : selectedBlocks) {
                    Block block = mc.world.getBlockState(pos).getBlock();
                    float r = 0.15f, g = 0.95f, b = 0.95f;
                    if (block == Blocks.ANCIENT_DEBRIS) { r = 1.0f; g = 0.20f; b = 0.75f; }
                    else if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) { r = 0.0f; g = 0.85f; b = 1.0f; }
                    else if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) { r = 0.1f; g = 1.0f; b = 0.2f; }
                    else if (block == Blocks.SPAWNER) { r = 1.0f; g = 0.35f; b = 0.1f; }
                    else if (block == Blocks.NETHER_PORTAL || block == Blocks.END_PORTAL) { r = 0.65f; g = 0.2f; b = 1.0f; }
                    addBoxLines(selectedLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, r, g, b, 1.0f);
                }
                try { BufferRenderer.drawWithGlobalProgram(selectedLines.end()); } catch (Exception ignored) {}
            }
        }

        if (baseFinder != null) {
            List<BlockPos> baseBlocks = baseFinder.getFoundBlocks();
            if (baseBlocks != null && !baseBlocks.isEmpty()) {
                int count = Math.min(baseBlocks.size(), MAX_RENDER_BASE);
                RenderSystem.lineWidth(2.0f);
                BufferBuilder baseLines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
                for (int i = 0; i < count; i++) {
                    BlockPos pos = baseBlocks.get(i);
                    addBoxLines(baseLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, 1.0f, 0.80f, 0.10f, 1.0f);
                    if (baseFinder.tracerLines) {
                        addLine(baseLines, mat,
                            (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                            1.0f, 0.80f, 0.10f, 0.75f);
                    }
                }
                try { BufferRenderer.drawWithGlobalProgram(baseLines.end()); } catch (Exception ignored) {}
            }
        }

        if (playerEspOn || crystalEspOn || tracersOn || mobEspOn || itemEspOn) {
            RenderSystem.lineWidth(1.8f);
            BufferBuilder lines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

            for (Entity e : mc.world.getEntities()) {
                if (e == null || e == mc.player || !e.isAlive()) continue;

                if (playerEspOn && e instanceof PlayerEntity
                        && mc.player.squaredDistanceTo(e) <= Math.pow(Math.min(
                            numberSetting(playerEspModule, "MaxRange", 64),
                            Math.min(numberSetting(playerEspModule, "MaxDistance", 96),
                                     numberSetting(playerEspModule, "PlayerEspMaxDist", 80))), 2)) {
                    Box b = interpolatedBox(e, tickDelta).expand(0.05);
                    if (boolSetting(playerEspModule, "ShowBox", true)
                            || boolSetting(playerEspModule, "PlayerBox3D", true)) {
                        addBoxLines(lines, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                            (float) b.maxX, (float) b.maxY, (float) b.maxZ, 0.10f, 0.95f, 1.00f, 0.95f);
                    }
                    if (boolSetting(playerEspModule, "ShowTracer", false)
                            || boolSetting(playerEspModule, "Tracers", false)
                            || boolSetting(playerEspModule, "PlayerTracerLine", false)) {
                        Vec3d targetCenter = b.getCenter();
                        addLine(lines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            (float) targetCenter.x, (float) targetCenter.y, (float) targetCenter.z,
                            0.10f, 0.95f, 1.00f, 0.90f);
                    }
                }

                if (crystalEspOn && e instanceof EndCrystalEntity
                        && mc.player.squaredDistanceTo(e) <= Math.pow(Math.min(
                            numberSetting(crystalEspModule, "CrystalRange", 32),
                            numberSetting(crystalEspModule, "MaxCrystalDist", 24)), 2)) {
                    Box b = interpolatedBox(e, tickDelta).expand(0.05);
                    addBoxLines(lines, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                        (float) b.maxX, (float) b.maxY, (float) b.maxZ, 0.95f, 0.25f, 0.95f, 0.95f);
                }

                if (mobEspOn && (e instanceof HostileEntity || e instanceof PassiveEntity)) {
                    boolean hostileAllowed = e instanceof HostileEntity
                        && boolSetting(mobEspModule, "HostileMobs", true);
                    boolean passiveAllowed = e instanceof PassiveEntity
                        && boolSetting(mobEspModule, "PassiveMobs", false);
                    boolean hostileOnly = boolSetting(mobEspModule, "HostileOnly", false);
                    int mobRange = Math.min(numberSetting(mobEspModule, "MobRange", 48),
                                            numberSetting(mobEspModule, "MaxMobDist", 64));
                    if ((hostileOnly ? hostileAllowed : hostileAllowed || passiveAllowed)
                            && mc.player.squaredDistanceTo(e) <= (double) mobRange * mobRange) {
                        Box b = interpolatedBox(e, tickDelta).expand(0.04);
                        float red = hostileAllowed ? 1.0f : 0.20f;
                        float green = hostileAllowed ? 0.20f : 0.95f;
                        addBoxLines(lines, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                            (float) b.maxX, (float) b.maxY, (float) b.maxZ, red, green, 0.25f, 0.95f);
                    }
                }

                if (itemEspOn && e instanceof ItemEntity
                        && mc.player.squaredDistanceTo(e) <= Math.pow(Math.min(
                            numberSetting(itemEspModule, "ItemRange", 48),
                            numberSetting(itemEspModule, "MaxItemDist", 48)), 2)) {
                    Box b = e.getBoundingBox().expand(0.04);
                    addBoxLines(lines, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                        (float) b.maxX, (float) b.maxY, (float) b.maxZ, 1.0f, 1.0f, 1.0f, 0.95f);
                }

                if (tracersOn) {
                    boolean isPlayer = e instanceof PlayerEntity;
                    boolean isHostile = e instanceof HostileEntity;
                    boolean isPassive = e instanceof PassiveEntity;
                    boolean playersOnly = boolSetting(tracersModule, "PlayersOnly", true);
                    boolean traceTarget = playersOnly
                        ? isPlayer
                        : (isPlayer && boolSetting(tracersModule, "TracePlayers", true))
                            || (isHostile && boolSetting(tracersModule, "TraceHostiles", false))
                            || (isPassive && boolSetting(tracersModule, "TracePassives", false));
                    int range = Math.min(numberSetting(tracersModule, "TracerRange", 64),
                                         numberSetting(tracersModule, "MaxTraceDist", 128));
                    if (traceTarget && mc.player.squaredDistanceTo(e) <= (double) range * range) {
                        Vec3d targetCenter = interpolatedBox(e, tickDelta).getCenter();
                        float r = 1.0f;
                        float g = isPlayer ? 0.35f : (isHostile ? 0.75f : 0.90f);
                        float bCol = isPlayer ? 0.35f : (isHostile ? 0.20f : 0.35f);
                        addLine(lines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            (float) targetCenter.x, (float) targetCenter.y, (float) targetCenter.z, r, g, bCol, 0.85f);
                    }
                }
            }
            try { BufferRenderer.drawWithGlobalProgram(lines.end()); } catch (Exception ignored) {}
        }

        if (chestEspOn || shulkerEspOn || spawnerEspOn) {
            int cx = mc.player.getChunkPos().x;
            int cz = mc.player.getChunkPos().z;
            int scanRange = 64;
            if (chestEspOn) scanRange = Math.max(scanRange, numberSetting(chestEspModule, "ChestRange", 48));
            if (shulkerEspOn) scanRange = Math.max(scanRange, numberSetting(shulkerEspModule, "ShulkerRange", 48));
            if (spawnerEspOn) scanRange = Math.max(scanRange, numberSetting(spawnerEspModule, "SpawnerRange", 48));
            int chunkRadius = Math.max(1, Math.min(4, (scanRange + 15) / 16));
            BufferBuilder blockLines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
                for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
                    WorldChunk chunk = mc.world.getChunk(cx + dx, cz + dz);
                    if (chunk == null) continue;
                    for (BlockEntity be : chunk.getBlockEntities().values()) {
                        BlockPos pos = be.getPos();
                        double distance = mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                        if (chestEspOn) {
                            Block block = mc.world.getBlockState(pos).getBlock();
                            int chestRange = Math.min(
                                numberSetting(chestEspModule, "ChestRange", 48),
                                Math.min(numberSetting(chestEspModule, "MaxDistance", 64),
                                         numberSetting(chestEspModule, "ChestEspMaxDist", 64)));
                            boolean normalChest = block == Blocks.CHEST
                                && boolSetting(chestEspModule, "Chests", true)
                                && boolSetting(chestEspModule, "ChestNormal", true);
                            boolean trappedChest = block == Blocks.TRAPPED_CHEST
                                && boolSetting(chestEspModule, "TrappedChests", true)
                                && boolSetting(chestEspModule, "ChestTrapped", true);
                            boolean enderChest = block == Blocks.ENDER_CHEST
                                && boolSetting(chestEspModule, "EnderChests", true)
                                && boolSetting(chestEspModule, "ChestEnder", true)
                                && boolSetting(chestEspModule, "IncludeEnderChest", true);
                            boolean barrel = block == Blocks.BARREL
                                && boolSetting(chestEspModule, "Barrels", true)
                                && boolSetting(chestEspModule, "ChestBarrel", true)
                                && boolSetting(chestEspModule, "IncludeBarrels", true);
                            boolean shulker = be instanceof ShulkerBoxBlockEntity
                                && boolSetting(chestEspModule, "Shulkers", true)
                                && boolSetting(chestEspModule, "ChestShulker", true)
                                && boolSetting(chestEspModule, "IncludeShulker", true);
                            if (distance <= (double) chestRange * chestRange
                                    && (normalChest || trappedChest || enderChest || barrel || shulker)) {
                                float cr = shulker ? 0.75f : (enderChest ? 0.35f : 1.0f);
                                float cg = shulker ? 0.25f : (enderChest ? 0.15f : 0.82f);
                                float cb = shulker ? 1.0f : (enderChest ? 0.95f : 0.10f);
                                addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                                    pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, cr, cg, cb, 1.0f);
                            }
                        }
                        if (shulkerEspOn && be instanceof ShulkerBoxBlockEntity
                                && distance <= Math.pow(numberSetting(shulkerEspModule, "MaxShulkerDist", 96), 2)) {
                            addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                                pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, 0.75f, 0.25f, 1.0f, 1.0f);
                        }
                        if (spawnerEspOn && be instanceof MobSpawnerBlockEntity
                                && distance <= Math.pow(numberSetting(spawnerEspModule, "MaxSpawnerDist", 96), 2)) {
                            addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                                pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, 1.0f, 0.35f, 0.15f, 1.0f);
                        }
                    }
                }
            }
            try { BufferRenderer.drawWithGlobalProgram(blockLines.end()); } catch (Exception ignored) {}
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static Box interpolatedBox(Entity entity, float tickDelta) {
        Vec3d lerped = entity.getLerpedPos(tickDelta);
        return entity.getBoundingBox().offset(lerped.subtract(entity.getPos()));
    }

    private static boolean boolSetting(Module module, String name, boolean fallback) {
        Setting setting = module == null ? null : module.getSetting(name);
        return setting == null ? fallback : setting.isEnabled();
    }

    private static int numberSetting(Module module, String name, int fallback) {
        Setting setting = module == null ? null : module.getSetting(name);
        return setting == null ? fallback : setting.getValue();
    }

    private static float[] oreColor(Block block) {
        if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE || block == Blocks.DIAMOND_BLOCK) {
            return new float[]{0.00f, 0.92f, 1.00f};
        }
        if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE || block == Blocks.EMERALD_BLOCK) {
            return new float[]{0.00f, 1.00f, 0.20f};
        }
        if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE || block == Blocks.GOLD_BLOCK) {
            return new float[]{1.00f, 0.95f, 0.00f};
        }
        if (block == Blocks.ANCIENT_DEBRIS) {
            return new float[]{1.00f, 0.20f, 0.80f};
        }
        if (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE || block == Blocks.REDSTONE_BLOCK) {
            return new float[]{1.00f, 0.10f, 0.20f};
        }
        if (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE || block == Blocks.LAPIS_BLOCK) {
            return new float[]{0.25f, 0.55f, 1.00f};
        }
        if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE || block == Blocks.IRON_BLOCK) {
            return new float[]{0.95f, 0.98f, 1.00f};
        }
        return new float[]{0.00f, 0.95f, 1.00f};
    }

    private static void addBoxQuads(BufferBuilder buf, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y1, z2).color(r, g, b, a);

        buf.vertex(mat, x1, y2, z1).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z1).color(r, g, b, a);

        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z1).color(r, g, b, a);

        buf.vertex(mat, x1, y1, z2).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z2).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z2).color(r, g, b, a);

        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x1, y1, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z1).color(r, g, b, a);

        buf.vertex(mat, x2, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z2).color(r, g, b, a);
    }

    private static void addBoxLines(BufferBuilder buf, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        addLine(buf, mat, x1, y1, z1, x2, y1, z1, r, g, b, a);
        addLine(buf, mat, x2, y1, z1, x2, y1, z2, r, g, b, a);
        addLine(buf, mat, x2, y1, z2, x1, y1, z2, r, g, b, a);
        addLine(buf, mat, x1, y1, z2, x1, y1, z1, r, g, b, a);

        addLine(buf, mat, x1, y2, z1, x2, y2, z1, r, g, b, a);
        addLine(buf, mat, x2, y2, z1, x2, y2, z2, r, g, b, a);
        addLine(buf, mat, x2, y2, z2, x1, y2, z2, r, g, b, a);
        addLine(buf, mat, x1, y2, z2, x1, y2, z1, r, g, b, a);

        addLine(buf, mat, x1, y1, z1, x1, y2, z1, r, g, b, a);
        addLine(buf, mat, x2, y1, z1, x2, y2, z1, r, g, b, a);
        addLine(buf, mat, x2, y1, z2, x2, y2, z2, r, g, b, a);
        addLine(buf, mat, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }

    private static void addLine(BufferBuilder buf, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
    }
}
