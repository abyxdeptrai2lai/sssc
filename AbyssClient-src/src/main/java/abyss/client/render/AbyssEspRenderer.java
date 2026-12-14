package abyss.client.render;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.module.pack.BaseFinder;
import abyss.client.module.pack.CrystalESP;
import abyss.client.module.pack.PlayerESP;
import abyss.client.module.pack.HealthTags;
import abyss.client.module.pack.HoleESP;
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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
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
    private static final int SPECIAL_SCAN_BUDGET_PER_FRAME = 4096;
    private static final int MAX_SPECIAL_BLOCKS = 1600;
    private static final int BLOCK_ENTITY_CHUNKS_PER_FRAME = 4;
    private static final int MAX_BLOCK_ENTITY_POSITIONS = 2000;
    private static final List<BlockPos> cachedBlockEntityPositions = new ArrayList<>();
    private static net.minecraft.world.World blockEntityScanWorld;
    private static int blockEntityCenterX = Integer.MIN_VALUE;
    private static int blockEntityCenterZ = Integer.MIN_VALUE;
    private static int blockEntityScanRadius = -1;
    private static int blockEntityScanRange = -1;
    private static int blockEntityScanDx;
    private static int blockEntityScanDz;
    private static boolean blockEntityScanActive;
    private static long blockEntityLastScanTick = Long.MIN_VALUE;
    private static long lastSpecialBlockScan = Long.MIN_VALUE;
    private static net.minecraft.world.World lastSpecialBlockWorld;
    private static BlockPos lastSpecialBlockCenter;
    private static List<BlockPos> cachedSpecialBlocks = List.of();
    private static final List<BlockPos> specialScanResults = new ArrayList<>();
    private static boolean specialScanActive;
    private static int specialScanRange;
    private static int specialMinX, specialMaxX, specialMinY, specialMaxY, specialMinZ, specialMaxZ;
    private static int specialScanX, specialScanY, specialScanZ;

    public static void renderAll(MinecraftClient mc, float tickDelta, Matrix4f worldViewMatrix) {
        if (mc == null || mc.player == null || mc.world == null || mc.gameRenderer == null) return;
        ModuleManager mm = ModuleManager.getInstance();
        if (mm == null) return;

        Xray xray = null;
        BaseFinder baseFinder = null;
        PlayerESP playerEspModule = null;
        HealthTags healthTagsModule = null;
        HoleESP holeEspModule = null;
        CrystalESP crystalEspModule = null;
        Tracers tracersModule = null;
        MobESP mobEspModule = null;
        ItemESP itemEspModule = null;
        ChestESP chestEspModule = null;
        ShulkerESP shulkerEspModule = null;
        SpawnerESP spawnerEspModule = null;
        abyss.client.module.pack.BlockESP blockEspModule = null;
        abyss.client.module.pack.BedESP bedEspModule = null;

        for (Module m : mm.getModules()) {
            if (m == null || !m.isEnabled()) continue;
            if (m instanceof Xray x) xray = x;
            else if (m instanceof BaseFinder bf) baseFinder = bf;
            else if (m instanceof PlayerESP p) playerEspModule = p;
            else if (m instanceof HealthTags healthTags) healthTagsModule = healthTags;
            else if (m instanceof HoleESP holeEsp) holeEspModule = holeEsp;
            else if (m instanceof CrystalESP c) crystalEspModule = c;
            else if (m instanceof Tracers t) tracersModule = t;
            else if (m instanceof MobESP mob) mobEspModule = mob;
            else if (m instanceof ItemESP item) itemEspModule = item;
            else if (m instanceof ChestESP chest) chestEspModule = chest;
            else if (m instanceof ShulkerESP shulker) shulkerEspModule = shulker;
            else if (m instanceof SpawnerESP spawner) spawnerEspModule = spawner;
            else if (m instanceof abyss.client.module.pack.BlockESP blockEsp) blockEspModule = blockEsp;
            else if (m instanceof abyss.client.module.pack.BedESP bedEsp) bedEspModule = bedEsp;
        }

        boolean playerEspOn = playerEspModule != null;
        boolean healthTagsOn = healthTagsModule != null;
        boolean holeEspOn = holeEspModule != null;
        boolean crystalEspOn = crystalEspModule != null;
        boolean tracersOn = tracersModule != null;
        boolean mobEspOn = mobEspModule != null;
        boolean itemEspOn = itemEspModule != null;
        boolean chestEspOn = chestEspModule != null;
        boolean shulkerEspOn = shulkerEspModule != null;
        boolean spawnerEspOn = spawnerEspModule != null;
        boolean blockEspOn = blockEspModule != null;
        boolean bedEspOn = bedEspModule != null;
        if (xray == null && baseFinder == null && !playerEspOn && !healthTagsOn && !holeEspOn && !crystalEspOn && !tracersOn && !mobEspOn && !itemEspOn && !chestEspOn && !shulkerEspOn && !spawnerEspOn && !blockEspOn && !bedEspOn) return;

        Camera camera = mc.gameRenderer.getCamera();
        if (camera == null) return;
        Vec3d camPos = camera.getPos();

        // Use the exact view matrix supplied by WorldRenderer. A translation-only
        // matrix drops camera rotation and makes ESP appear only in some view directions.
        Matrix4f mat = worldViewMatrix == null ? new Matrix4f().translation(
            (float) -camPos.x, (float) -camPos.y, (float) -camPos.z) : new Matrix4f(worldViewMatrix);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // Each block-based ESP also needs depth bypass; otherwise BedESP and
        // BlockESP disappear behind terrain while the entity ESPs remain visible.
        boolean disableDepth = (xray != null && xray.throughWalls) || baseFinder != null
            || playerEspOn || healthTagsOn || holeEspOn || crystalEspOn || tracersOn || mobEspOn || itemEspOn
            || chestEspOn || shulkerEspOn || spawnerEspOn || blockEspOn || bedEspOn;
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
            if (xray.throughWalls) RenderSystem.disableDepthTest();
            else RenderSystem.enableDepthTest();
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

        // The Xray pass has its own ThroughWalls setting. Restore the ESP depth
        // policy so another enabled overlay cannot override the Xray option.
        if (disableDepth) RenderSystem.disableDepthTest();
        else RenderSystem.enableDepthTest();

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
                    if (baseFinder.shouldRenderTracers()) {
                        addLine(baseLines, mat,
                            (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                            1.0f, 0.80f, 0.10f, 0.75f);
                    }
                }
                try { BufferRenderer.drawWithGlobalProgram(baseLines.end()); } catch (Exception ignored) {}
            }
        }

        if (playerEspOn || healthTagsOn || crystalEspOn || tracersOn || mobEspOn || itemEspOn) {
            RenderSystem.lineWidth(1.8f);
            BufferBuilder lines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

            for (Entity e : mc.world.getEntities()) {
                if (e == null || e == mc.player || !e.isAlive()) continue;

                if (playerEspOn && e instanceof PlayerEntity
                        && mc.player.squaredDistanceTo(e) <= Math.pow(Math.max(1, numberSetting(playerEspModule, "MaxRange", 64)), 2)) {
                    Box b = interpolatedBox(e, tickDelta).expand(0.05);
                    boolean showPlayerBox = boolSetting(playerEspModule, "ShowBox", true)
                        && boolSetting(playerEspModule, "PlayerBox3D", true);
                    String renderMode = modeSetting(playerEspModule, "RenderMode", "Box");
                    String boxStyle = modeSetting(playerEspModule, "BoxStyle", "FullBox");
                    boolean cornerMode = "Corner".equals(renderMode) || "Both".equals(renderMode)
                        || "Corner".equals(boxStyle) || "2D".equals(boxStyle);
                    boolean fullMode = !"Corner".equals(renderMode)
                        && !"Corner".equals(boxStyle) && !"2D".equals(boxStyle);
                    float playerRed = boolSetting(playerEspModule, "HighlightEnemyBlue", false) ? 0.10f : 0.10f;
                    float playerGreen = boolSetting(playerEspModule, "HighlightEnemyBlue", false) ? 0.35f : 0.95f;
                    float playerBlue = 1.00f;

                    if (showPlayerBox) {
                        RenderSystem.lineWidth(Math.max(1.0f, Math.min(5.0f,
                            numberSetting(playerEspModule, "LineWidth", 1))));
                        if (fullMode) {
                            addBoxLines(lines, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                                (float) b.maxX, (float) b.maxY, (float) b.maxZ,
                                playerRed, playerGreen, playerBlue, 0.95f);
                        }
                        if (cornerMode) {
                            addCornerBoxLines(lines, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                                (float) b.maxX, (float) b.maxY, (float) b.maxZ,
                                playerRed, playerGreen, playerBlue, 0.95f);
                        }
                    }

                    boolean showPlayerTracer = boolSetting(playerEspModule, "ShowTracer", false)
                        || boolSetting(playerEspModule, "Tracers", false)
                        || boolSetting(playerEspModule, "PlayerTracerLine", false);
                    if (showPlayerTracer) {
                        Vec3d center = b.getCenter();
                        addLine(lines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            (float) center.x, (float) center.y, (float) center.z,
                            playerRed, playerGreen, playerBlue, 0.9f);
                    }

                    boolean showPlayerHealth = boolSetting(playerEspModule, "ShowHealth", true)
                        && boolSetting(playerEspModule, "HealthBar", true)
                        && boolSetting(playerEspModule, "PlayerHealthBar", true);
                    if (showPlayerHealth && e instanceof LivingEntity playerLiving
                            && playerLiving.getMaxHealth() > 0.0f) {
                        float healthRatio = Math.max(0.0f, Math.min(1.0f,
                            playerLiving.getHealth() / playerLiving.getMaxHealth()));
                        float hx = (float) b.minX - 0.08f;
                        float hz = (float) b.minZ;
                        addLine(lines, mat, hx, (float) b.minY, hz,
                            hx, (float) b.maxY, hz, 0.85f, 0.12f, 0.12f, 0.95f);
                        addLine(lines, mat, hx, (float) b.minY, hz,
                            hx, (float) (b.minY + (b.maxY - b.minY) * healthRatio), hz,
                            0.15f, 1.0f, 0.2f, 1.0f);
                    }
                }

                if (crystalEspOn && e instanceof EndCrystalEntity
                        && mc.player.squaredDistanceTo(e) <= Math.pow(Math.max(1, numberSetting(crystalEspModule, "CrystalRange", 32)), 2)) {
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
                    int mobRange = Math.max(1, numberSetting(mobEspModule, "MobRange", 48));
                    if ((hostileOnly ? hostileAllowed : hostileAllowed || passiveAllowed)
                            && mc.player.squaredDistanceTo(e) <= (double) mobRange * mobRange) {
                        Box b = interpolatedBox(e, tickDelta).expand(0.04);
                        float red = hostileAllowed ? 1.0f : 0.20f;
                        float green = hostileAllowed ? 0.20f : 0.95f;
                        addBoxLines(lines, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                            (float) b.maxX, (float) b.maxY, (float) b.maxZ, red, green, 0.25f, 0.95f);
                        if (e instanceof LivingEntity living
                                && boolSetting(mobEspModule, "ShowHealth", true)
                                && living.getMaxHealth() > 0.0f) {
                            float healthRatio = Math.max(0.0f, Math.min(1.0f,
                                living.getHealth() / living.getMaxHealth()));
                            float hx = (float) b.minX - 0.08f;
                            float hz = (float) b.minZ;
                            addLine(lines, mat, hx, (float) b.minY, hz,
                                hx, (float) b.maxY, hz, 0.9f, 0.12f, 0.12f, 0.95f);
                            addLine(lines, mat, hx, (float) b.minY, hz,
                                hx, (float) (b.minY + (b.maxY - b.minY) * healthRatio), hz,
                                0.15f, 1.0f, 0.2f, 1.0f);
                        }
                    }
                }

                if (healthTagsOn && e instanceof LivingEntity tagged
                        && tagged.getMaxHealth() > 0.0f
                        && mc.player.squaredDistanceTo(e) <= (double) healthTagsModule.getMaxDistance() * healthTagsModule.getMaxDistance()) {
                    Box healthBox = interpolatedBox(e, tickDelta).expand(0.04);
                    float barX = (float) healthBox.maxX + 0.08f;
                    float barZ = (float) healthBox.minZ;
                    float bottom = (float) healthBox.minY;
                    float top = (float) healthBox.maxY;
                    float height = Math.max(0.25f, top - bottom);

                    if (healthTagsModule.showHearts()) {
                        float healthRatio = Math.max(0.0f, Math.min(1.0f, tagged.getHealth() / tagged.getMaxHealth()));
                        addLine(lines, mat, barX, bottom, barZ, barX, top, barZ, 0.75f, 0.12f, 0.12f, 0.9f);
                        addLine(lines, mat, barX, bottom, barZ,
                            barX, bottom + height * healthRatio, barZ, 0.15f, 1.0f, 0.25f, 1.0f);
                    }
                    float absorption = tagged.getAbsorptionAmount();
                    if (healthTagsModule.showAbsorption() && absorption > 0.0f) {
                        float absorptionHeight = Math.min(0.35f, 0.08f * absorption);
                        addLine(lines, mat, barX + 0.035f, top, barZ,
                            barX + 0.035f, top + absorptionHeight, barZ, 1.0f, 0.78f, 0.12f, 1.0f);
                    }
                }

                if (itemEspOn && e instanceof ItemEntity item
                        && mc.player.squaredDistanceTo(e) <= Math.pow(Math.max(1, numberSetting(itemEspModule, "ItemRange", 48)), 2)
                        && (!boolSetting(itemEspModule, "OnlyValuables", false) || isValuable(item))) {
                    Box b = interpolatedBox(e, tickDelta).expand(0.04);
                    addBoxLines(lines, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                        (float) b.maxX, (float) b.maxY, (float) b.maxZ, 1.0f, 1.0f, 1.0f, 0.95f);

                    boolean showItemName = boolSetting(itemEspModule, "ShowItemNames", true);
                    boolean showStackCount = boolSetting(itemEspModule, "ShowCount", true)
                        && boolSetting(itemEspModule, "ShowStackCount", true);
                    String itemLabel = showItemName ? item.getStack().getName().getString() : "";
                    if (showStackCount) {
                        String count = "x" + item.getStack().getCount();
                        itemLabel = itemLabel.isEmpty() ? count : itemLabel + " " + count;
                    }
                    if (!itemLabel.isBlank()) {
                        Vec3d labelPos = new Vec3d(b.getCenter().x, b.maxY + 0.22, b.getCenter().z);
                        drawWorldLabel(mc, camera, labelPos, itemLabel, 0xFFFFFFFF);
                    }
                }

                if (tracersOn) {
                    boolean isPlayer = e instanceof PlayerEntity;
                    boolean isHostile = e instanceof HostileEntity;
                    boolean isPassive = e instanceof PassiveEntity;
                    boolean playersOnly = boolSetting(tracersModule, "PlayersOnly", true);
                    boolean tracePlayers = boolSetting(tracersModule, "TracePlayers", true);
                    boolean traceTarget = (isPlayer && tracePlayers)
                        || (!playersOnly && ((isHostile && boolSetting(tracersModule, "TraceHostiles", false))
                            || (isPassive && boolSetting(tracersModule, "TracePassives", false))));
                    int range = Math.max(1, numberSetting(tracersModule, "TracerRange", 64));
                    double distanceSq = mc.player.squaredDistanceTo(e);
                    if (traceTarget && distanceSq <= (double) range * range) {
                        Vec3d targetCenter = interpolatedBox(e, tickDelta).getCenter();
                        float r = 1.0f;
                        float g = isPlayer ? 0.35f : (isHostile ? 0.75f : 0.90f);
                        float bCol = isPlayer ? 0.35f : (isHostile ? 0.20f : 0.35f);
                        if (boolSetting(tracersModule, "DistanceColor", true) && range > 0) {
                            float ratio = Math.min(1.0f, (float) (Math.sqrt(distanceSq) / range));
                            r = ratio;
                            g = 1.0f - ratio;
                            bCol = 0.15f;
                        }
                        addLine(lines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            (float) targetCenter.x, (float) targetCenter.y, (float) targetCenter.z, r, g, bCol, 0.85f);
                    }
                }
            }
            try { BufferRenderer.drawWithGlobalProgram(lines.end()); } catch (Exception ignored) {}
        }

        if (holeEspOn) {
            List<Box> holes = holeEspModule.getFoundHoles();
            if (holes != null && !holes.isEmpty()) {
                BufferBuilder holeLines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
                int count = Math.min(holes.size(), 300);
                for (int i = 0; i < count; i++) {
                    Box hole = holes.get(i);
                    addBoxLines(holeLines, mat,
                        (float) hole.minX, (float) hole.minY, (float) hole.minZ,
                        (float) hole.maxX, (float) hole.maxY, (float) hole.maxZ,
                        0.15f, 1.0f, 0.35f, 0.95f);
                }
                try { BufferRenderer.drawWithGlobalProgram(holeLines.end()); } catch (Exception ignored) {}
            }
        }

        if (blockEspOn || bedEspOn) {
            List<BlockPos> specialBlocks = getSpecialBlocks(mc, blockEspModule, bedEspModule);
            BufferBuilder specialLines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            int rendered = 0;
            for (BlockPos pos : specialBlocks) {
                if (rendered >= 500) break;
                Block block = mc.world.getBlockState(pos).getBlock();
                double distanceSq = mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                float r = 0.25f, g = 0.85f, b = 1.0f;
                boolean show = false;
                if (blockEspOn && isBlockEspTarget(block, blockEspModule)) {
                    int range = Math.max(1, numberSetting(blockEspModule, "SearchRange", 32));
                    show = distanceSq <= (double) range * range;
                    if (block == Blocks.ANCIENT_DEBRIS) { r = 1.0f; g = 0.2f; b = 0.75f; }
                    else if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) { r = 0.1f; g = 0.9f; b = 1.0f; }
                    else if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) { r = 0.1f; g = 1.0f; b = 0.25f; }
                    else if (block == Blocks.SPAWNER) { r = 1.0f; g = 0.35f; b = 0.1f; }
                    else if (block == Blocks.NETHER_PORTAL) { r = 0.7f; g = 0.2f; b = 1.0f; }
                } else if (bedEspOn && mc.world.getBlockState(pos).isIn(BlockTags.BEDS)) {
                    int range = Math.max(1, numberSetting(bedEspModule, "BedRange", 48));
                    show = distanceSq <= (double) range * range;
                    r = 1.0f; g = 0.35f; b = 0.55f;
                }
                if (show) {
                    addBoxLines(specialLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, r, g, b, 1.0f);
                    if (bedEspOn && mc.world.getBlockState(pos).isIn(BlockTags.BEDS)) {
                        if (boolSetting(bedEspModule, "TracersToBed", false)) {
                            addLine(specialLines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                                pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f, r, g, b, 0.9f);
                        }
                        if (boolSetting(bedEspModule, "ShowDistance", true)) {
                            String distanceLabel = String.format(java.util.Locale.ROOT,
                                "%.1fm", Math.sqrt(distanceSq));
                            drawWorldLabel(mc, camera,
                                new Vec3d(pos.getX() + 0.5, pos.getY() + 1.12, pos.getZ() + 0.5),
                                distanceLabel, 0xFFFFAACC);
                        }
                    }
                    rendered++;
                }
            }
            try { BufferRenderer.drawWithGlobalProgram(specialLines.end()); } catch (Exception ignored) {}
        }

        if (chestEspOn || shulkerEspOn || spawnerEspOn) {
            int scanRange = 8;
            if (chestEspOn) scanRange = Math.max(scanRange, Math.min(192,
                Math.max(8, numberSetting(chestEspModule, "ChestRange", 48))));
            if (shulkerEspOn) scanRange = Math.max(scanRange, Math.min(192,
                Math.max(8, numberSetting(shulkerEspModule, "ShulkerRange", 48))));
            if (spawnerEspOn) scanRange = Math.max(scanRange, Math.min(192,
                Math.max(8, numberSetting(spawnerEspModule, "SpawnerRange", 48))));

            List<BlockPos> blockEntityPositions = getNearbyBlockEntityPositions(mc, scanRange);
            BufferBuilder blockLines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            BufferBuilder blockFills = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            int filledBoxes = 0;

            for (BlockPos pos : blockEntityPositions) {
                double distance = mc.player.squaredDistanceTo(
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                BlockEntity be = mc.world.getBlockEntity(pos);
                if (be == null) continue;

                Block blockAtPos = mc.world.getBlockState(pos).getBlock();
                boolean outlineOnly = boolSetting(chestEspModule, "OutlineOnly", false);
                int chestRange = Math.max(1, numberSetting(chestEspModule, "ChestRange", 48));
                boolean inChestRange = distance <= (double) chestRange * chestRange;

                boolean normalChest = blockAtPos == Blocks.CHEST
                    && boolSetting(chestEspModule, "Chests", true)
                    && boolSetting(chestEspModule, "ChestNormal", true);
                boolean trappedChest = blockAtPos == Blocks.TRAPPED_CHEST
                    && boolSetting(chestEspModule, "TrappedChests", true)
                    && boolSetting(chestEspModule, "ChestTrapped", true);

                if (chestEspOn && be instanceof ChestBlockEntity && inChestRange
                        && (normalChest || trappedChest)) {
                    float red = trappedChest ? 0.95f : 1.0f;
                    float green = trappedChest ? 0.40f : 0.82f;
                    float blue = trappedChest ? 0.10f : 0.10f;
                    if (!outlineOnly) {
                        addBoxQuads(blockFills, mat, pos.getX(), pos.getY(), pos.getZ(),
                            pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                            red, green, blue, 0.16f);
                        filledBoxes++;
                    }
                    addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                        red, green, blue, 1.0f);
                    if (boolSetting(chestEspModule, "Tracers", false)) {
                        addLine(blockLines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                            red, green, blue, 0.9f);
                    }
                }

                if (chestEspOn && be instanceof EnderChestBlockEntity && inChestRange
                        && boolSetting(chestEspModule, "EnderChests", true)
                        && boolSetting(chestEspModule, "ChestEnder", true)
                        && boolSetting(chestEspModule, "IncludeEnderChest", true)) {
                    if (!outlineOnly) {
                        addBoxQuads(blockFills, mat, pos.getX(), pos.getY(), pos.getZ(),
                            pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                            0.65f, 0.2f, 0.9f, 0.16f);
                        filledBoxes++;
                    }
                    addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                        0.65f, 0.2f, 0.9f, 1.0f);
                    if (boolSetting(chestEspModule, "Tracers", false)) {
                        addLine(blockLines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                            0.65f, 0.2f, 0.9f, 0.9f);
                    }
                }

                if (chestEspOn && be instanceof BarrelBlockEntity && inChestRange
                        && boolSetting(chestEspModule, "Barrels", true)
                        && boolSetting(chestEspModule, "ChestBarrel", true)
                        && boolSetting(chestEspModule, "IncludeBarrels", true)) {
                    if (!outlineOnly) {
                        addBoxQuads(blockFills, mat, pos.getX(), pos.getY(), pos.getZ(),
                            pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                            0.65f, 0.45f, 0.2f, 0.16f);
                        filledBoxes++;
                    }
                    addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                        0.65f, 0.45f, 0.2f, 1.0f);
                    if (boolSetting(chestEspModule, "Tracers", false)) {
                        addLine(blockLines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                            0.65f, 0.45f, 0.2f, 0.9f);
                    }
                }

                if (be instanceof ShulkerBoxBlockEntity) {
                    boolean chestAllowsShulker = chestEspOn && inChestRange
                        && boolSetting(chestEspModule, "Shulkers", true)
                        && boolSetting(chestEspModule, "ChestShulker", true)
                        && boolSetting(chestEspModule, "IncludeShulker", true);
                    int shulkerRange = shulkerEspOn
                        ? Math.max(1, numberSetting(shulkerEspModule, "ShulkerRange", 48)) : 0;
                    boolean shulkerModuleAllows = shulkerEspOn
                        && distance <= (double) shulkerRange * shulkerRange;
                    if (chestAllowsShulker || shulkerModuleAllows) {
                        float[] rgb = shulkerRgb(blockAtPos,
                            shulkerEspOn && boolSetting(shulkerEspModule, "ColorByDye", true));
                        if (!outlineOnly && chestAllowsShulker) {
                            addBoxQuads(blockFills, mat, pos.getX(), pos.getY(), pos.getZ(),
                                pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                                rgb[0], rgb[1], rgb[2], 0.16f);
                            filledBoxes++;
                        }
                        addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                            pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                            rgb[0], rgb[1], rgb[2], 1.0f);
                        if (shulkerEspOn && boolSetting(shulkerEspModule, "ShowContents", true)
                                && be instanceof ShulkerBoxBlockEntity shulker) {
                            String contents = getShulkerContentsLabel(shulker);
                            if (!contents.isBlank()) {
                                drawWorldLabel(mc, camera,
                                    new Vec3d(pos.getX() + 0.5, pos.getY() + 1.12, pos.getZ() + 0.5),
                                    contents, 0xFFFFFFFF);
                            }
                        }
                        if ((shulkerModuleAllows && boolSetting(shulkerEspModule, "TracersToShulker", false))
                                || (chestAllowsShulker && boolSetting(chestEspModule, "Tracers", false))) {
                            addLine(blockLines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                                pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                                rgb[0], rgb[1], rgb[2], 0.9f);
                        }
                    }
                }

                if (spawnerEspOn && be instanceof MobSpawnerBlockEntity
                        && distance <= Math.pow(Math.max(1, numberSetting(spawnerEspModule, "SpawnerRange", 48)), 2)) {
                    addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                        1.0f, 0.35f, 0.15f, 1.0f);
                    if (boolSetting(spawnerEspModule, "TracersToSpawner", false)) {
                        addLine(blockLines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                            1.0f, 0.35f, 0.15f, 0.9f);
                    }
                    if (boolSetting(spawnerEspModule, "ShowSpawnerType", true)
                            && be instanceof MobSpawnerBlockEntity spawner) {
                        Entity preview = spawner.getLogic().getRenderedEntity(mc.world, pos);
                        String spawnName = preview == null ? "Spawner" : preview.getName().getString();
                        drawWorldLabel(mc, camera,
                            new Vec3d(pos.getX() + 0.5, pos.getY() + 1.12, pos.getZ() + 0.5),
                            spawnName, 0xFFFFA36B);
                    }
                }
            }

            if (filledBoxes > 0) {
                try { BufferRenderer.drawWithGlobalProgram(blockFills.end()); } catch (Exception ignored) {}
            } else {
                blockFills.end();
            }
            try { BufferRenderer.drawWithGlobalProgram(blockLines.end()); } catch (Exception ignored) {}
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.lineWidth(1.0f);
    }

    private static List<BlockPos> getNearbyBlockEntityPositions(MinecraftClient mc, int range) {
        int chunkX = mc.player.getChunkPos().x;
        int chunkZ = mc.player.getChunkPos().z;
        int radius = Math.min(13, Math.max(1, (Math.max(1, range) + 15) / 16 + 1));
        long worldTick = mc.world.getTime();

        boolean cacheInvalid = blockEntityScanWorld != mc.world
            || blockEntityCenterX != chunkX
            || blockEntityCenterZ != chunkZ
            || blockEntityScanRadius != radius
            || blockEntityScanRange != range;
        boolean refreshDue = !blockEntityScanActive
            && worldTick - blockEntityLastScanTick >= 20L;

        if (cacheInvalid || refreshDue) {
            blockEntityScanWorld = mc.world;
            blockEntityCenterX = chunkX;
            blockEntityCenterZ = chunkZ;
            blockEntityScanRadius = radius;
            blockEntityScanRange = range;
            blockEntityScanDx = -radius;
            blockEntityScanDz = -radius;
            blockEntityScanActive = true;
            cachedBlockEntityPositions.clear();
        }

        int visitedChunks = 0;
        while (blockEntityScanActive && visitedChunks < BLOCK_ENTITY_CHUNKS_PER_FRAME) {
            WorldChunk chunk = mc.world.getChunk(
                blockEntityCenterX + blockEntityScanDx,
                blockEntityCenterZ + blockEntityScanDz);
            if (chunk != null) {
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    if (!(entity instanceof ChestBlockEntity)
                            && !(entity instanceof EnderChestBlockEntity)
                            && !(entity instanceof BarrelBlockEntity)
                            && !(entity instanceof ShulkerBoxBlockEntity)
                            && !(entity instanceof MobSpawnerBlockEntity)) {
                        continue;
                    }
                    BlockPos pos = entity.getPos();
                    double distanceSq = mc.player.squaredDistanceTo(
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (distanceSq <= (double) range * range
                            && cachedBlockEntityPositions.size() < MAX_BLOCK_ENTITY_POSITIONS) {
                        cachedBlockEntityPositions.add(pos.toImmutable());
                    }
                }
            }

            blockEntityScanDz++;
            if (blockEntityScanDz > radius) {
                blockEntityScanDz = -radius;
                blockEntityScanDx++;
                if (blockEntityScanDx > radius) {
                    blockEntityScanActive = false;
                    blockEntityLastScanTick = worldTick;
                }
            }
            visitedChunks++;
        }
        return cachedBlockEntityPositions;
    }

    private static String getShulkerContentsLabel(ShulkerBoxBlockEntity shulker) {
        if (shulker == null || shulker.isEmpty()) return "";
        StringBuilder label = new StringBuilder("Shulker: ");
        int shown = 0;
        for (int i = 0; i < shulker.size() && shown < 3; i++) {
            net.minecraft.item.ItemStack stack = shulker.getStack(i);
            if (stack.isEmpty()) continue;
            if (shown > 0) label.append(", ");
            String itemName = stack.getName().getString();
            label.append(itemName).append(" x").append(stack.getCount());
            shown++;
        }
        int remaining = 0;
        for (int i = 0; i < shulker.size(); i++) {
            if (!shulker.getStack(i).isEmpty()) remaining++;
        }
        if (remaining > shown) label.append(" +").append(remaining - shown);
        return label.toString();
    }

    private static void drawWorldLabel(MinecraftClient mc, Camera camera,
            Vec3d worldPosition, String text, int color) {
        if (mc == null || mc.textRenderer == null || camera == null || text == null || text.isBlank()) return;
        Vec3d cameraPosition = camera.getPos();
        MatrixStack matrices = new MatrixStack();
        matrices.translate(
            worldPosition.x - cameraPosition.x,
            worldPosition.y - cameraPosition.y,
            worldPosition.z - cameraPosition.z);
        matrices.multiply(camera.getRotation());
        matrices.scale(-0.025f, -0.025f, 0.025f);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
        int width = mc.textRenderer.getWidth(text);
        mc.textRenderer.draw(text, -width / 2.0f, 0.0f, color, true, matrix, consumers,
            TextRenderer.TextLayerType.SEE_THROUGH, 0x40000000, 15728880);
        consumers.draw();
    }

    private static float[] shulkerRgb(Block block, boolean colorByDye) {
        if (!colorByDye) return new float[]{0.75f, 0.25f, 1.0f};
        String id = net.minecraft.registry.Registries.BLOCK.getId(block).getPath();
        if (id.startsWith("white_")) return new float[]{0.92f, 0.92f, 0.92f};
        if (id.startsWith("orange_")) return new float[]{1.0f, 0.52f, 0.12f};
        if (id.startsWith("magenta_")) return new float[]{0.85f, 0.25f, 0.72f};
        if (id.startsWith("light_blue_")) return new float[]{0.35f, 0.72f, 1.0f};
        if (id.startsWith("yellow_")) return new float[]{1.0f, 0.90f, 0.18f};
        if (id.startsWith("lime_")) return new float[]{0.55f, 0.9f, 0.18f};
        if (id.startsWith("pink_")) return new float[]{1.0f, 0.55f, 0.72f};
        if (id.startsWith("gray_")) return new float[]{0.40f, 0.42f, 0.45f};
        if (id.startsWith("light_gray_")) return new float[]{0.72f, 0.73f, 0.70f};
        if (id.startsWith("cyan_")) return new float[]{0.20f, 0.72f, 0.72f};
        if (id.startsWith("purple_") || id.equals("shulker_box")) return new float[]{0.75f, 0.25f, 1.0f};
        if (id.startsWith("blue_")) return new float[]{0.18f, 0.32f, 0.9f};
        if (id.startsWith("brown_")) return new float[]{0.55f, 0.34f, 0.18f};
        if (id.startsWith("green_")) return new float[]{0.20f, 0.55f, 0.20f};
        if (id.startsWith("red_")) return new float[]{0.9f, 0.16f, 0.16f};
        if (id.startsWith("black_")) return new float[]{0.18f, 0.18f, 0.20f};
        return new float[]{0.75f, 0.25f, 1.0f};
    }

    private static boolean isValuable(ItemEntity item) {
        if (item == null || item.getStack().isEmpty()) return false;
        String id = net.minecraft.registry.Registries.ITEM.getId(item.getStack().getItem()).toString();
        return id.contains("diamond") || id.contains("netherite") || id.contains("ancient_debris")
            || id.contains("emerald") || id.contains("gold_ingot") || id.contains("iron_ingot")
            || id.contains("totem_of_undying") || id.contains("enchanted_golden_apple")
            || id.contains("shulker_box") || id.contains("elytra");
    }

    private static List<BlockPos> getSpecialBlocks(MinecraftClient mc,
            abyss.client.module.pack.BlockESP blockEsp, abyss.client.module.pack.BedESP bedEsp) {
        long now = mc.world.getTime();
        BlockPos center = mc.player.getBlockPos();

        int range = 8;
        if (blockEsp != null) {
            range = Math.max(range, Math.min(64,
                Math.max(8, numberSetting(blockEsp, "SearchRange", 32))));
        }
        if (bedEsp != null) {
            range = Math.max(range, Math.min(64,
                Math.max(8, numberSetting(bedEsp, "BedRange", 48))));
        }

        boolean worldChanged = lastSpecialBlockWorld != mc.world;
        boolean moved = lastSpecialBlockCenter == null
            || lastSpecialBlockCenter.getSquaredDistance(center) >= 16.0;
        boolean rangeChanged = specialScanRange != range;
        boolean refreshDue = !specialScanActive && now - lastSpecialBlockScan >= 20L;

        if (worldChanged || moved || rangeChanged || refreshDue) {
            lastSpecialBlockWorld = mc.world;
            lastSpecialBlockCenter = center.toImmutable();
            specialScanRange = range;

            specialMinX = center.getX() - range;
            specialMaxX = center.getX() + range;
            specialMinY = Math.max(mc.world.getBottomY(), center.getY() - 12);
            specialMaxY = Math.min(mc.world.getTopY() - 1, center.getY() + 12);
            specialMinZ = center.getZ() - range;
            specialMaxZ = center.getZ() + range;
            specialScanX = specialMinX;
            specialScanY = specialMinY;
            specialScanZ = specialMinZ;

            specialScanResults.clear();
            cachedSpecialBlocks = List.of();
            specialScanActive = true;
        }

        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int checked = 0;
        while (specialScanActive && checked < SPECIAL_SCAN_BUDGET_PER_FRAME) {
            mutable.set(specialScanX, specialScanY, specialScanZ);
            Block block = mc.world.getBlockState(mutable).getBlock();
            boolean target = (blockEsp != null && isBlockEspTarget(block, blockEsp))
                || (bedEsp != null && mc.world.getBlockState(mutable).isIn(BlockTags.BEDS));
            if (target && specialScanResults.size() < MAX_SPECIAL_BLOCKS) {
                specialScanResults.add(mutable.toImmutable());
            }

            specialScanZ++;
            if (specialScanZ > specialMaxZ) {
                specialScanZ = specialMinZ;
                specialScanY++;
                if (specialScanY > specialMaxY) {
                    specialScanY = specialMinY;
                    specialScanX++;
                    if (specialScanX > specialMaxX) {
                        specialScanActive = false;
                        lastSpecialBlockScan = now;
                    }
                }
            }
            checked++;
        }

        cachedSpecialBlocks = List.copyOf(specialScanResults);
        return cachedSpecialBlocks;
    }

    private static boolean isBlockEspTarget(Block block, abyss.client.module.pack.BlockESP module) {
        if (module == null) return false;
        if (!boolSetting(module, "OreFilter", true) && isOreBlock(block)) return true;
        if (block == Blocks.ANCIENT_DEBRIS && boolSetting(module, "AncientDebris", true)) return true;
        if ((block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE)
                && boolSetting(module, "DiamondOre", true)) return true;
        if ((block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE)
                && boolSetting(module, "EmeraldOre", true)) return true;
        if (block == Blocks.SPAWNER && boolSetting(module, "SpawnerBlock", true)) return true;
        return block == Blocks.NETHER_PORTAL && boolSetting(module, "PortalBlock", false);
    }

    private static boolean isOreBlock(Block block) {
        return block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE
            || block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE
            || block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE
            || block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE
            || block == Blocks.NETHER_GOLD_ORE
            || block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE
            || block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE
            || block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE
            || block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE
            || block == Blocks.NETHER_QUARTZ_ORE || block == Blocks.ANCIENT_DEBRIS;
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

    private static String modeSetting(Module module, String name, String fallback) {
        Setting setting = module == null ? null : module.getSetting(name);
        return setting == null ? fallback : setting.getMode();
    }

    private static void addCornerBoxLines(BufferBuilder buf, Matrix4f mat,
            float x1, float y1, float z1, float x2, float y2, float z2,
            float r, float g, float b, float a) {
        float sx = Math.max(0.04f, (x2 - x1) * 0.25f);
        float sy = Math.max(0.04f, (y2 - y1) * 0.25f);
        float sz = Math.max(0.04f, (z2 - z1) * 0.25f);

        // Bottom four corners.
        addLine(buf, mat, x1, y1, z1, x1 + sx, y1, z1, r, g, b, a);
        addLine(buf, mat, x1, y1, z1, x1, y1 + sy, z1, r, g, b, a);
        addLine(buf, mat, x1, y1, z1, x1, y1, z1 + sz, r, g, b, a);
        addLine(buf, mat, x2, y1, z1, x2 - sx, y1, z1, r, g, b, a);
        addLine(buf, mat, x2, y1, z1, x2, y1 + sy, z1, r, g, b, a);
        addLine(buf, mat, x2, y1, z1, x2, y1, z1 + sz, r, g, b, a);
        addLine(buf, mat, x1, y1, z2, x1 + sx, y1, z2, r, g, b, a);
        addLine(buf, mat, x1, y1, z2, x1, y1 + sy, z2, r, g, b, a);
        addLine(buf, mat, x1, y1, z2, x1, y1, z2 - sz, r, g, b, a);
        addLine(buf, mat, x2, y1, z2, x2 - sx, y1, z2, r, g, b, a);
        addLine(buf, mat, x2, y1, z2, x2, y1 + sy, z2, r, g, b, a);
        addLine(buf, mat, x2, y1, z2, x2, y1, z2 - sz, r, g, b, a);

        // Top four corners.
        addLine(buf, mat, x1, y2, z1, x1 + sx, y2, z1, r, g, b, a);
        addLine(buf, mat, x1, y2, z1, x1, y2 - sy, z1, r, g, b, a);
        addLine(buf, mat, x1, y2, z1, x1, y2, z1 + sz, r, g, b, a);
        addLine(buf, mat, x2, y2, z1, x2 - sx, y2, z1, r, g, b, a);
        addLine(buf, mat, x2, y2, z1, x2, y2 - sy, z1, r, g, b, a);
        addLine(buf, mat, x2, y2, z1, x2, y2, z1 + sz, r, g, b, a);
        addLine(buf, mat, x1, y2, z2, x1 + sx, y2, z2, r, g, b, a);
        addLine(buf, mat, x1, y2, z2, x1, y2 - sy, z2, r, g, b, a);
        addLine(buf, mat, x1, y2, z2, x1, y2, z2 - sz, r, g, b, a);
        addLine(buf, mat, x2, y2, z2, x2 - sx, y2, z2, r, g, b, a);
        addLine(buf, mat, x2, y2, z2, x2, y2 - sy, z2, r, g, b, a);
        addLine(buf, mat, x2, y2, z2, x2, y2, z2 - sz, r, g, b, a);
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
