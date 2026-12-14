package abyss.client.render;

import abyss.client.module.Module;
import abyss.client.util.FriendManager;
import abyss.client.module.ModuleManager;
import abyss.client.module.pack.BaseFinder;
import abyss.client.module.pack.AirPlace;
import abyss.client.module.pack.AntiBot;
import abyss.client.module.pack.BedESP;
import abyss.client.module.pack.HoleESP;
import abyss.client.module.pack.HealthTags;
import abyss.client.module.pack.BlockESP;
import abyss.client.module.pack.CrystalESP;
import abyss.client.module.pack.PlayerESP;
import abyss.client.module.pack.MobESP;
import abyss.client.module.pack.ItemESP;
import abyss.client.module.pack.ChestESP;
import abyss.client.module.pack.ShulkerESP;
import abyss.client.module.pack.SpawnerESP;
import abyss.client.module.pack.Tracers;
import abyss.client.module.pack.Nametags;
import abyss.client.module.pack.Waypoints;
import abyss.client.module.pack.Xray;
import abyss.client.ui.Setting;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.LivingEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.registry.tag.BlockTags;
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
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class AbyssEspRenderer {
    private static final int MAX_RENDER_ORES = 2500;
    private static final int MAX_RENDER_BASE = 250;

    public static void renderAll(MinecraftClient mc, float tickDelta, Matrix4f worldViewMatrix) {
        if (mc == null || mc.player == null || mc.world == null || mc.gameRenderer == null) return;
        ModuleManager mm = ModuleManager.getInstance();
        if (mm == null) return;

        Xray xray = null;
        BaseFinder baseFinder = null;
        BedESP bedEspModule = null;
        HoleESP holeEspModule = null;
        HealthTags healthTagsModule = null;
        PlayerESP playerEspModule = null;
        CrystalESP crystalEspModule = null;
        Tracers tracersModule = null;
        MobESP mobEspModule = null;
        ItemESP itemEspModule = null;
        ChestESP chestEspModule = null;
        ShulkerESP shulkerEspModule = null;
        SpawnerESP spawnerEspModule = null;
        BlockESP blockEspModule = null;
        Nametags nametagsModule = null;
        Waypoints waypointsModule = null;
        AirPlace airPlaceModule = null;

        for (Module m : mm.getModules()) {
            if (m == null || !m.isEnabled()) continue;
            if (m instanceof Xray x) xray = x;
            else if (m instanceof BaseFinder bf) baseFinder = bf;
            else if (m instanceof BedESP bed) bedEspModule = bed;
            else if (m instanceof HoleESP hole) holeEspModule = hole;
            else if (m instanceof HealthTags health) healthTagsModule = health;
            else if (m instanceof PlayerESP p) playerEspModule = p;
            else if (m instanceof CrystalESP c) crystalEspModule = c;
            else if (m instanceof Tracers t) tracersModule = t;
            else if (m instanceof MobESP mob) mobEspModule = mob;
            else if (m instanceof ItemESP item) itemEspModule = item;
            else if (m instanceof ChestESP chest) chestEspModule = chest;
            else if (m instanceof ShulkerESP shulker) shulkerEspModule = shulker;
            else if (m instanceof SpawnerESP spawner) spawnerEspModule = spawner;
            else if (m instanceof BlockESP blockEsp) blockEspModule = blockEsp;
            else if (m instanceof Nametags tags) nametagsModule = tags;
            else if (m instanceof Waypoints waypoints) waypointsModule = waypoints;
            else if (m instanceof AirPlace airPlace) airPlaceModule = airPlace;
        }

        boolean bedEspOn = bedEspModule != null;
        boolean holeEspOn = holeEspModule != null;
        boolean healthTagsOn = healthTagsModule != null;
        boolean playerEspOn = playerEspModule != null;
        boolean crystalEspOn = crystalEspModule != null;
        boolean tracersOn = tracersModule != null;
        boolean mobEspOn = mobEspModule != null;
        boolean itemEspOn = itemEspModule != null;
        boolean chestEspOn = chestEspModule != null;
        boolean shulkerEspOn = shulkerEspModule != null;
        boolean spawnerEspOn = spawnerEspModule != null;
        boolean blockEspOn = blockEspModule != null;
        boolean nametagsOn = nametagsModule != null;
        boolean waypointsOn = waypointsModule != null;
        boolean airPlaceOn = airPlaceModule != null;
        if (xray == null && baseFinder == null && !bedEspOn && !holeEspOn && !healthTagsOn && !playerEspOn && !crystalEspOn && !tracersOn && !mobEspOn && !itemEspOn && !chestEspOn && !shulkerEspOn && !spawnerEspOn && !blockEspOn && !nametagsOn && !waypointsOn && !airPlaceOn) return;

        Camera camera = mc.gameRenderer.getCamera();
        if (camera == null) return;
        Vec3d camPos = camera.getPos();

        // AbyssRuntimeHooks already supplies a complete camera view matrix (rotation + translation).
        // Applying camera translation here a second time shifts every ESP primitive away from its entity.
        Matrix4f mat = worldViewMatrix == null ? new Matrix4f().translation((float)-camPos.x, (float)-camPos.y, (float)-camPos.z) : new Matrix4f(worldViewMatrix);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        boolean disableDepth = (xray != null && xray.throughWalls) || baseFinder != null || bedEspOn || holeEspOn || playerEspOn || crystalEspOn || tracersOn || mobEspOn || itemEspOn || chestEspOn || shulkerEspOn || spawnerEspOn;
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

        if (airPlaceOn) {
            BlockPos previewPos = AirPlace.getPreviewPos(mc);
            if (previewPos != null) {
                BufferBuilder previewFill = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
                addBoxQuads(previewFill, mat, previewPos.getX(), previewPos.getY(), previewPos.getZ(),
                    previewPos.getX() + 1f, previewPos.getY() + 1f, previewPos.getZ() + 1f,
                    0.20f, 0.85f, 1.0f, 0.18f);
                try { BufferRenderer.drawWithGlobalProgram(previewFill.end()); } catch (Exception ignored) {}
                BufferBuilder previewLines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
                addBoxLines(previewLines, mat, previewPos.getX(), previewPos.getY(), previewPos.getZ(),
                    previewPos.getX() + 1f, previewPos.getY() + 1f, previewPos.getZ() + 1f,
                    0.20f, 0.85f, 1.0f, 0.95f);
                try { BufferRenderer.drawWithGlobalProgram(previewLines.end()); } catch (Exception ignored) {}
            }
        }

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

        if (waypointsOn) {
            BufferBuilder waypointLines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            String currentDimension = mc.world.getRegistryKey().getValue().toString();
            for (Waypoints.Waypoint waypoint : Waypoints.getWaypoints()) {
                if (!currentDimension.equals(waypoint.dimension())) continue;
                Vec3d pos = waypoint.position();
                addBoxLines(waypointLines, mat, (float)pos.x - 0.25f, (float)pos.y, (float)pos.z - 0.25f,
                    (float)pos.x + 0.25f, (float)pos.y + 1.0f, (float)pos.z + 0.25f,
                    1.0f, 0.75f, 0.10f, 1.0f);
                if (Waypoints.showBeam()) {
                    addLine(waypointLines, mat, (float)rayOrigin.x, (float)rayOrigin.y, (float)rayOrigin.z,
                        (float)pos.x, (float)pos.y + 0.5f, (float)pos.z, 1.0f, 0.75f, 0.10f, 0.85f);
                }
                int distance = (int)mc.player.getPos().distanceTo(pos);
                drawWorldPositionLabel(mc, camera, camPos,
                    new Vec3d(pos.x, pos.y + 1.2, pos.z),
                    waypoint.name() + " " + distance + "m", 0xFFFFDD88);
            }
            try { BufferRenderer.drawWithGlobalProgram(waypointLines.end()); } catch (Exception ignored) {}
        }

        if (holeEspOn) {
            BufferBuilder holeLines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            for (BlockPos pos : holeEspModule.getFoundHoles()) {
                int color = holeEspModule.getHoleColor(pos);
                float red = ((color >> 16) & 255) / 255.0f;
                float green = ((color >> 8) & 255) / 255.0f;
                float blue = (color & 255) / 255.0f;
                addBoxLines(holeLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1.0f, pos.getY() + 1.95f, pos.getZ() + 1.0f, red, green, blue, 1.0f);
            }
            try { BufferRenderer.drawWithGlobalProgram(holeLines.end()); } catch (Exception ignored) {}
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
                    if (boolSetting(baseFinder, "TracerLines", baseFinder.tracerLines)) {
                        addLine(baseLines, mat,
                            (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                            1.0f, 0.80f, 0.10f, 0.75f);
                    }
                }
                try { BufferRenderer.drawWithGlobalProgram(baseLines.end()); } catch (Exception ignored) {}
            }
        }

        if (playerEspOn || crystalEspOn || tracersOn || mobEspOn || itemEspOn || healthTagsOn || nametagsOn) {
            RenderSystem.lineWidth(1.8f);
            BufferBuilder lines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

            for (Entity e : mc.world.getEntities()) {
                if (e == null || e == mc.player || !e.isAlive()) continue;
                if (e instanceof PlayerEntity playerEntity && AntiBot.isBot(mc, playerEntity)) continue;

                if (playerEspOn && e instanceof PlayerEntity
                        && mc.player.squaredDistanceTo(e) <= Math.pow(Math.min(
                            numberSetting(playerEspModule, "MaxRange", 64),
                            Math.min(numberSetting(playerEspModule, "MaxDistance", 96),
                                     numberSetting(playerEspModule, "PlayerEspMaxDist", 80))), 2)) {
                    Box b = interpolatedBox(e, tickDelta).expand(0.05);
                    boolean friend = e instanceof PlayerEntity friendPlayer && FriendManager.isFriend(friendPlayer);
                    float red = friend ? 0.20f : 0.10f;
                    float green = friend ? 1.00f : (boolSetting(playerEspModule, "HighlightEnemyBlue", false) ? 0.35f : 0.95f);
                    float blue = friend ? 0.25f : (boolSetting(playerEspModule, "HighlightEnemyBlue", false) ? 1.00f : 1.00f);
                    if (boolSetting(playerEspModule, "TeamColor", false) && e instanceof PlayerEntity teamPlayer
                            && teamPlayer.getScoreboardTeam() != null
                            && teamPlayer.getScoreboardTeam().getColor().getColorValue() != null) {
                        int teamColor = teamPlayer.getScoreboardTeam().getColor().getColorValue();
                        red = ((teamColor >> 16) & 255) / 255.0f;
                        green = ((teamColor >> 8) & 255) / 255.0f;
                        blue = (teamColor & 255) / 255.0f;
                    }
                    String renderMode = settingMode(playerEspModule, "RenderMode", "Box");
                    String boxStyle = settingMode(playerEspModule, "BoxStyle", "FullBox");
                    boolean showBox = boolSetting(playerEspModule, "ShowBox", true)
                        || boolSetting(playerEspModule, "PlayerBox3D", true);
                    if (showBox) {
                        boolean corner = "Corner".equalsIgnoreCase(renderMode)
                            || "Corner".equalsIgnoreCase(boxStyle) || "2D".equalsIgnoreCase(boxStyle);
                        boolean full = "Box".equalsIgnoreCase(renderMode)
                            || "Both".equalsIgnoreCase(renderMode)
                            || "FullBox".equalsIgnoreCase(boxStyle);
                        if (corner) addCornerBoxLines(lines, mat, b, red, green, blue, 0.95f);
                        if (full) addBoxLines(lines, mat, (float)b.minX, (float)b.minY, (float)b.minZ,
                            (float)b.maxX, (float)b.maxY, (float)b.maxZ, red, green, blue, 0.95f);
                    }
                    if (boolSetting(playerEspModule, "ShowTracer", false)
                            || boolSetting(playerEspModule, "Tracers", false)
                            || boolSetting(playerEspModule, "PlayerTracerLine", false)) {
                        Vec3d targetCenter = b.getCenter();
                        addLine(lines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            (float) targetCenter.x, (float) targetCenter.y, (float) targetCenter.z,
                            0.10f, 0.95f, 1.00f, 0.90f);
                    }
                    if (boolSetting(playerEspModule, "ShowNametagLine", true)) {
                        Vec3d lineStart = new Vec3d(e.getX(), e.getY() + e.getHeight(), e.getZ());
                        Vec3d lineEnd = new Vec3d(e.getX(), e.getY() + e.getHeight() + 0.35, e.getZ());
                        addLine(lines, mat, (float)lineStart.x, (float)lineStart.y, (float)lineStart.z,
                            (float)lineEnd.x, (float)lineEnd.y, (float)lineEnd.z,
                            red, green, blue, 0.9f);
                    }
                }

                if (nametagsOn && e instanceof PlayerEntity tagged
                        && mc.player.squaredDistanceTo(e) <= Math.pow(numberSetting(nametagsModule, "MaxTagDist", 64), 2)) {
                    StringBuilder label = new StringBuilder(tagged.getName().getString());
                    if (boolSetting(nametagsModule, "Health", boolSetting(nametagsModule, "ShowHealth", true))
                            && boolSetting(nametagsModule, "ShowHPNumber", true)) {
                        label.append("  ").append(String.format(Locale.ROOT, "%.1f❤", tagged.getHealth()));
                    }
                    if (boolSetting(nametagsModule, "Distance", boolSetting(nametagsModule, "ShowDistance", true))
                            && boolSetting(nametagsModule, "ShowDistMeters", true)) {
                        label.append("  ").append((int)mc.player.distanceTo(tagged)).append("m");
                    }
                    if (boolSetting(nametagsModule, "Ping", boolSetting(nametagsModule, "ShowPing", true))
                            && boolSetting(nametagsModule, "ShowPingMs", true)
                            && mc.getNetworkHandler() != null) {
                        var entry = mc.getNetworkHandler().getPlayerListEntry(tagged.getUuid());
                        if (entry != null) label.append("  ").append(entry.getLatency()).append("ms");
                    }
                    if (boolSetting(nametagsModule, "Gamemode", boolSetting(nametagsModule, "ShowGamemode", false))
                            && mc.getNetworkHandler() != null) {
                        var entry = mc.getNetworkHandler().getPlayerListEntry(tagged.getUuid());
                        if (entry != null) label.append("  ").append(entry.getGameMode().getName());
                    }
                    if (boolSetting(nametagsModule, "Items", boolSetting(nametagsModule, "ShowHeldItem", true))) {
                        if (boolSetting(nametagsModule, "ShowMainHand", true)) {
                            String main = tagged.getMainHandStack().isEmpty() ? "" : tagged.getMainHandStack().getName().getString();
                            if (!main.isEmpty()) label.append("  ").append(main);
                        }
                        if (boolSetting(nametagsModule, "ShowOffhand", true)) {
                            String off = tagged.getOffHandStack().isEmpty() ? "" : tagged.getOffHandStack().getName().getString();
                            if (!off.isEmpty()) label.append(" / ").append(off);
                        }
                    }
                    float scale = Math.max(0.5f, Math.min(2.0f,
                        numberSetting(nametagsModule, "NametagScalePct",
                            numberSetting(nametagsModule, "ScalePct", numberSetting(nametagsModule, "TagScale", 100))) / 100.0f));
                    drawWorldLabelScaled(mc, camera, camPos, tagged, label.toString(), 0xFFFFFFFF, scale,
                        boolSetting(nametagsModule, "Background", boolSetting(nametagsModule, "ShowBackground", true)) ? 0x88000000 : 0);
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

                if (itemEspOn && e instanceof ItemEntity itemEntity
                        && mc.player.squaredDistanceTo(e) <= Math.pow(Math.min(
                            numberSetting(itemEspModule, "ItemRange", 48),
                            numberSetting(itemEspModule, "MaxItemDist", 48)), 2)) {
                    ItemStack stack = itemEntity.getStack();
                    if (boolSetting(itemEspModule, "OnlyValuables", false) && !isValuableItem(stack)) continue;
                    Box b = e.getBoundingBox().expand(0.04);
                    addBoxLines(lines, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                        (float) b.maxX, (float) b.maxY, (float) b.maxZ, 1.0f, 1.0f, 1.0f, 0.95f);
                    if (boolSetting(itemEspModule, "ShowItemNames", true)) {
                        String label = stack.getName().getString();
                        if (boolSetting(itemEspModule, "ShowStackCount", boolSetting(itemEspModule, "ShowCount", true))
                                && stack.getCount() > 1) label += " x" + stack.getCount();
                        drawWorldLabel(mc, camera, camPos, e, label, 0xFFFFFFFF);
                    }
                }

                if (tracersOn) {
                    boolean isPlayer = e instanceof PlayerEntity;
                    boolean isHostile = e instanceof HostileEntity;
                    boolean isPassive = e instanceof PassiveEntity;
                    boolean playersOnly = boolSetting(tracersModule, "PlayersOnly", true);
                    boolean tracePlayers = boolSetting(tracersModule, "TracePlayers", true);
                    boolean traceTarget = playersOnly
                        ? (isPlayer && tracePlayers)
                        : (isPlayer && tracePlayers)
                            || (isHostile && boolSetting(tracersModule, "TraceHostiles", false))
                            || (isPassive && boolSetting(tracersModule, "TracePassives", false));
                    int range = Math.min(numberSetting(tracersModule, "TracerRange", 64),
                                         numberSetting(tracersModule, "MaxTraceDist", 128));
                    if (traceTarget && mc.player.squaredDistanceTo(e) <= (double) range * range) {
                        Vec3d targetCenter = interpolatedBox(e, tickDelta).getCenter();
                        float r = 1.0f;
                        float g = isPlayer ? 0.35f : (isHostile ? 0.75f : 0.90f);
                        float bCol = isPlayer ? 0.35f : (isHostile ? 0.20f : 0.35f);
                        if (boolSetting(tracersModule, "DistanceColor", true)) {
                            float factor = (float)Math.min(1.0, mc.player.distanceTo(e) / Math.max(1.0, range));
                            g = 1.0f - factor * 0.75f;
                            bCol = factor * 0.85f;
                        }
                        addLine(lines, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            (float) targetCenter.x, (float) targetCenter.y, (float) targetCenter.z, r, g, bCol, 0.85f);
                    }
                }
                if (e instanceof LivingEntity living && shouldDrawHealthLabel(
                        e, mc, playerEspModule, mobEspModule, healthTagsModule)) {
                    String label = String.format(Locale.ROOT, "%.1f", living.getHealth());
                    if (healthTagsOn && boolSetting(healthTagsModule, "ShowAbsorption", true)
                            && living.getAbsorptionAmount() > 0.0f) {
                        label += " +" + String.format(Locale.ROOT, "%.1f", living.getAbsorptionAmount());
                    }
                    drawWorldLabel(mc, camera, camPos, e, label, 0xFFFFFFFF);
                }
            }
            try { BufferRenderer.drawWithGlobalProgram(lines.end()); } catch (Exception ignored) {}
            mc.getBufferBuilders().getEntityVertexConsumers().draw();
        }

        if (chestEspOn || shulkerEspOn || spawnerEspOn || bedEspOn) {
            int cx = mc.player.getChunkPos().x;
            int cz = mc.player.getChunkPos().z;
            int scanRange = 64;
            if (chestEspOn) scanRange = Math.max(scanRange, numberSetting(chestEspModule, "ChestRange", 48));
            if (shulkerEspOn) scanRange = Math.max(scanRange, numberSetting(shulkerEspModule, "ShulkerRange", 48));
            if (spawnerEspOn) scanRange = Math.max(scanRange, numberSetting(spawnerEspModule, "SpawnerRange", 48));
            if (bedEspOn) scanRange = Math.max(scanRange, numberSetting(bedEspModule, "BedRange", 48));
            int chunkRadius = Math.max(1, Math.min(4, (scanRange + 15) / 16));
            BufferBuilder blockLines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            BufferBuilder blockFills = chestEspOn && !boolSetting(chestEspModule, "OutlineOnly", false)
                ? tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR) : null;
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
                                if (blockFills != null) {
                                    addBoxQuads(blockFills, mat, pos.getX(), pos.getY(), pos.getZ(),
                                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, cr, cg, cb, 0.18f);
                                }
                                addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                                    pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, cr, cg, cb, 1.0f);
                                if (boolSetting(chestEspModule, "Tracers", false)) {
                                    addLine(blockLines, mat, (float)rayOrigin.x, (float)rayOrigin.y, (float)rayOrigin.z,
                                        pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f, cr, cg, cb, 0.9f);
                                }
                            }
                        }
                        if (shulkerEspOn && be instanceof ShulkerBoxBlockEntity shulker
                                && distance <= Math.pow(numberSetting(shulkerEspModule, "MaxShulkerDist", 96), 2)) {
                            float sr = 0.75f, sg = 0.25f, sb = 1.0f;
                            if (boolSetting(shulkerEspModule, "ColorByDye", true)) {
                                String id = mc.world.getBlockState(pos).getBlock().getTranslationKey();
                                if (id.contains("red_")) { sr=0.95f; sg=0.20f; sb=0.20f; }
                                else if (id.contains("blue_")) { sr=0.20f; sg=0.35f; sb=0.95f; }
                                else if (id.contains("green_")) { sr=0.20f; sg=0.75f; sb=0.25f; }
                                else if (id.contains("yellow_")) { sr=0.95f; sg=0.85f; sb=0.20f; }
                                else if (id.contains("purple_")) { sr=0.60f; sg=0.25f; sb=0.85f; }
                                else if (id.contains("pink_")) { sr=0.95f; sg=0.50f; sb=0.70f; }
                                else if (id.contains("black_")) { sr=0.18f; sg=0.18f; sb=0.18f; }
                                else if (id.contains("white_")) { sr=0.95f; sg=0.95f; sb=0.95f; }
                                else if (id.contains("orange_")) { sr=0.95f; sg=0.50f; sb=0.15f; }
                                else if (id.contains("cyan_")) { sr=0.20f; sg=0.75f; sb=0.80f; }
                            }
                            addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                                pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, sr, sg, sb, 1.0f);
                            if (boolSetting(shulkerEspModule, "TracersToShulker", false)) {
                                addLine(blockLines, mat, (float)rayOrigin.x, (float)rayOrigin.y, (float)rayOrigin.z,
                                    pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f, sr, sg, sb, 0.9f);
                            }
                            if (boolSetting(shulkerEspModule, "ShowContents", true)) {
                                int occupied = 0;
                                for (int slot = 0; slot < shulker.size(); slot++) {
                                    if (!shulker.getStack(slot).isEmpty()) occupied++;
                                }
                                drawWorldPositionLabel(mc, camera, camPos,
                                    new Vec3d(pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5),
                                    "Shulker " + occupied + " stacks", 0xFFDDAAFF);
                            }
                        }
                        if (spawnerEspOn && be instanceof MobSpawnerBlockEntity
                                && distance <= Math.pow(numberSetting(spawnerEspModule, "MaxSpawnerDist", 96), 2)) {
                            addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                                pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f, 1.0f, 0.35f, 0.15f, 1.0f);
                            if (boolSetting(spawnerEspModule, "TracersToSpawner", false)) {
                                addLine(blockLines, mat, (float)rayOrigin.x, (float)rayOrigin.y, (float)rayOrigin.z,
                                    pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f, 1.0f, 0.35f, 0.15f, 0.9f);
                            }
                            if (boolSetting(spawnerEspModule, "ShowSpawnerType", true)) {
                                drawWorldPositionLabel(mc, camera, camPos,
                                    new Vec3d(pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5),
                                    "Spawner", 0xFFFF9966);
                            }
                        }
                    }
                }
            }
            if (bedEspOn) {
                int bedRange = Math.min(numberSetting(bedEspModule, "BedRange", 48),
                                        numberSetting(bedEspModule, "MaxBedDist", 64));
                for (BlockPos pos : bedEspModule.getFoundBeds()) {
                    if (!mc.world.getBlockState(pos).isIn(BlockTags.BEDS)) continue;
                    double distance = mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (distance > (double)bedRange * bedRange) continue;
                    addBoxLines(blockLines, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1.0f, pos.getY() + 0.6f, pos.getZ() + 1.0f, 0.95f, 0.20f, 0.45f, 1.0f);
                    if (bedEspModule.tracersToBed()) {
                        addLine(blockLines, mat, (float)rayOrigin.x, (float)rayOrigin.y, (float)rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.3f, pos.getZ() + 0.5f, 0.95f, 0.20f, 0.45f, 0.9f);
                    }
                    if (bedEspModule.showDistance()) {
                        drawWorldPositionLabel(mc, camera, camPos,
                            new Vec3d(pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5),
                            "Bed " + (int)Math.sqrt(distance) + "m", 0xFFFF88AA);
                    }
                }
            }
            if (blockFills != null) {
                try { BufferRenderer.drawWithGlobalProgram(blockFills.end()); } catch (Exception ignored) {}
            }
            try { BufferRenderer.drawWithGlobalProgram(blockLines.end()); } catch (Exception ignored) {}
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static boolean isValuableItem(ItemStack stack) {
        return stack.isOf(Items.DIAMOND) || stack.isOf(Items.EMERALD)
            || stack.isOf(Items.ANCIENT_DEBRIS) || stack.isOf(Items.NETHERITE_INGOT)
            || stack.isOf(Items.GOLD_INGOT) || stack.isOf(Items.IRON_INGOT)
            || stack.isOf(Items.TOTEM_OF_UNDYING) || stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)
            || stack.isOf(Items.ENDER_PEARL);
    }

    private static boolean shouldDrawHealthLabel(Entity entity, MinecraftClient mc,
            PlayerESP playerEsp, MobESP mobEsp, HealthTags healthTags) {
        if (healthTags != null && entity instanceof PlayerEntity
                && boolSetting(healthTags, "ShowHearts", true)
                && mc.player.squaredDistanceTo(entity) <= 128.0 * 128.0) return true;
        if (entity instanceof PlayerEntity && playerEsp != null
                && boolSetting(playerEsp, "ShowHealth", true)
                && mc.player.squaredDistanceTo(entity) <= 96.0 * 96.0) return true;
        return (entity instanceof HostileEntity || entity instanceof PassiveEntity)
            && mobEsp != null && boolSetting(mobEsp, "ShowHealth", true)
            && mc.player.squaredDistanceTo(entity) <= Math.pow(Math.min(
                numberSetting(mobEsp, "MobRange", 96), numberSetting(mobEsp, "MaxMobDist", 128)), 2);
    }

    private static void drawWorldLabel(MinecraftClient mc, Camera camera, Vec3d cameraPos,
                                       Entity entity, String text, int color) {
        drawWorldLabelScaled(mc, camera, cameraPos, entity, text, color, 1.0f, 0);
    }

    private static void drawWorldLabelScaled(MinecraftClient mc, Camera camera, Vec3d cameraPos,
                                             Entity entity, String text, int color, float scale, int background) {
        drawWorldPositionLabelScaled(mc, camera, cameraPos,
            new Vec3d(entity.getX(), entity.getY() + entity.getHeight() + 0.35, entity.getZ()),
            text, color, scale, background);
    }

    private static void drawWorldPositionLabel(MinecraftClient mc, Camera camera, Vec3d cameraPos,
                                               Vec3d worldPos, String text, int color) {
        drawWorldPositionLabelScaled(mc, camera, cameraPos, worldPos, text, color, 1.0f, 0);
    }

    private static void drawWorldPositionLabelScaled(MinecraftClient mc, Camera camera, Vec3d cameraPos,
                                                      Vec3d worldPos, String text, int color, float scale, int background) {
        MatrixStack matrices = new MatrixStack();
        matrices.translate(worldPos.x - cameraPos.x, worldPos.y - cameraPos.y, worldPos.z - cameraPos.z);
        matrices.multiply(camera.getRotation());
        float safeScale = Math.max(0.5f, Math.min(2.0f, scale));
        matrices.scale(-0.025f * safeScale, -0.025f * safeScale, 0.025f * safeScale);
        matrices.translate(-mc.textRenderer.getWidth(text) / 2.0f, 0.0f, 0.0f);
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
        mc.textRenderer.draw(text, 0.0f, 0.0f, color, true, matrices.peek().getPositionMatrix(),
            consumers, TextRenderer.TextLayerType.SEE_THROUGH, background, 0xF000F0);
    }

    private static void addCornerBoxLines(BufferBuilder buf, Matrix4f mat, Box box,
                                           float r, float g, float b, float a) {
        float x0=(float)box.minX, x1=(float)box.maxX;
        float y0=(float)box.minY, y1=(float)box.maxY;
        float z0=(float)box.minZ, z1=(float)box.maxZ;
        float dx=(x1-x0)*0.28f, dy=(y1-y0)*0.28f, dz=(z1-z0)*0.28f;
        for (int ix=0;ix<2;ix++) for (int iy=0;iy<2;iy++) for (int iz=0;iz<2;iz++) {
            float x=ix==0?x0:x1, y=iy==0?y0:y1, z=iz==0?z0:z1;
            addLine(buf,mat,x,y,z,x+(ix==0?dx:-dx),y,z,r,g,b,a);
            addLine(buf,mat,x,y,z,x,y+(iy==0?dy:-dy),z,r,g,b,a);
            addLine(buf,mat,x,y,z,x,y,z+(iz==0?dz:-dz),r,g,b,a);
        }
    }

    private static Box interpolatedBox(Entity entity, float tickDelta) {
        Vec3d lerped = entity.getLerpedPos(tickDelta);
        return entity.getBoundingBox().offset(lerped.subtract(entity.getPos()));
    }

    private static String settingMode(Module module, String name, String fallback) {
        Setting setting = module == null ? null : module.getSetting(name);
        return setting == null ? fallback : setting.getMode();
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
