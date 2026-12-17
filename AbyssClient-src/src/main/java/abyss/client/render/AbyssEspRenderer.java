package abyss.client.render;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.module.pack.BaseFinder;
import abyss.client.module.pack.CrystalESP;
import abyss.client.module.pack.PlayerESP;
import abyss.client.module.pack.Tracers;
import abyss.client.module.pack.Xray;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class AbyssEspRenderer {
    private static final int MAX_RENDER_ORES = 450;
    private static final int MAX_RENDER_BASE = 250;

    public static void renderAll(MinecraftClient mc, float tickDelta) {
        renderAll(mc);
    }

    public static void renderAll(MinecraftClient mc) {
        if (mc == null || mc.player == null || mc.world == null || mc.gameRenderer == null) return;
        ModuleManager mm = ModuleManager.getInstance();
        if (mm == null) return;

        Xray xray = null;
        BaseFinder baseFinder = null;
        boolean playerEspOn = false;
        boolean crystalEspOn = false;
        boolean tracersOn = false;

        for (Module m : mm.getModules()) {
            if (m == null || !m.isEnabled()) continue;
            if (m instanceof Xray x) xray = x;
            else if (m instanceof BaseFinder bf) baseFinder = bf;
            else if (m instanceof PlayerESP) playerEspOn = true;
            else if (m instanceof CrystalESP) crystalEspOn = true;
            else if (m instanceof Tracers) tracersOn = true;
        }

        if (xray == null && baseFinder == null && !playerEspOn && !crystalEspOn && !tracersOn) return;

        Camera camera = mc.gameRenderer.getCamera();
        if (camera == null) return;
        Vec3d camPos = camera.getCameraPos();

        MatrixStack matrices = new MatrixStack();
        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f mat = matrices.peek().getPositionMatrix();

        boolean seeThrough = (xray != null && xray.throughWalls)
            || baseFinder != null || playerEspOn || crystalEspOn || tracersOn;
        RenderLayer lineLayer = seeThrough ? RenderLayers.linesTranslucent() : RenderLayers.lines();
        RenderLayer fillLayer = RenderLayers.debugFilledBox();

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer fillVertices = immediate.getBuffer(fillLayer);
        VertexConsumer lineVertices = immediate.getBuffer(lineLayer);

        Vec3d rayOrigin = mc.player.getEyePos()
            .add(Vec3d.fromPolar(camera.getPitch(), camera.getYaw()).multiply(0.35));

        if (xray != null) {
            List<BlockPos> ores = xray.getFoundOres();
            if (ores != null && !ores.isEmpty()) {
                int count = Math.min(ores.size(), MAX_RENDER_ORES);
                for (int i = 0; i < count; i++) {
                    BlockPos pos = ores.get(i);
                    Block block = mc.world.getBlockState(pos).getBlock();
                    if (!xray.isTargetOre(block)) continue;
                    float[] rgb = oreColor(block);
                    addBoxQuads(fillVertices, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                        rgb[0], rgb[1], rgb[2], 0.34f);
                    addBoxLines(lineVertices, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                        rgb[0], rgb[1], rgb[2], 1.0f);

                    if (xray.tracerLines) {
                        addLine(lineVertices, mat,
                            (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                            rgb[0], rgb[1], rgb[2], 0.85f);
                    }
                }
            }
        }

        if (baseFinder != null) {
            List<BlockPos> baseBlocks = baseFinder.getFoundBlocks();
            if (baseBlocks != null && !baseBlocks.isEmpty()) {
                int count = Math.min(baseBlocks.size(), MAX_RENDER_BASE);
                for (int i = 0; i < count; i++) {
                    BlockPos pos = baseBlocks.get(i);
                    addBoxLines(lineVertices, mat, pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1f, pos.getY() + 1f, pos.getZ() + 1f,
                        1.0f, 0.80f, 0.10f, 1.0f);
                    if (baseFinder.tracerLines) {
                        addLine(lineVertices, mat,
                            (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                            pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f,
                            1.0f, 0.80f, 0.10f, 0.75f);
                    }
                }
            }
        }

        for (Entity e : mc.world.getEntities()) {
            if (e == null || e == mc.player || !e.isAlive()) continue;

            if (playerEspOn && e instanceof PlayerEntity) {
                Box b = e.getBoundingBox().expand(0.05);
                addBoxLines(lineVertices, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                    (float) b.maxX, (float) b.maxY, (float) b.maxZ,
                    0.10f, 0.95f, 1.00f, 0.95f);
            }

            if (crystalEspOn && e instanceof EndCrystalEntity) {
                Box b = e.getBoundingBox().expand(0.05);
                addBoxLines(lineVertices, mat, (float) b.minX, (float) b.minY, (float) b.minZ,
                    (float) b.maxX, (float) b.maxY, (float) b.maxZ,
                    0.95f, 0.25f, 0.95f, 0.95f);
            }

            if (tracersOn && (e instanceof PlayerEntity || e instanceof EndCrystalEntity || e instanceof HostileEntity)) {
                Vec3d targetCenter = e.getBoundingBox().getCenter();
                float r = (e instanceof PlayerEntity) ? 1.0f : ((e instanceof EndCrystalEntity) ? 0.85f : 1.0f);
                float g = (e instanceof PlayerEntity) ? 0.35f : ((e instanceof EndCrystalEntity) ? 0.30f : 0.75f);
                float bCol = (e instanceof PlayerEntity) ? 0.35f : ((e instanceof EndCrystalEntity) ? 1.0f : 0.20f);
                addLine(lineVertices, mat, (float) rayOrigin.x, (float) rayOrigin.y, (float) rayOrigin.z,
                    (float) targetCenter.x, (float) targetCenter.y, (float) targetCenter.z,
                    r, g, bCol, 0.85f);
            }
        }

        immediate.draw(fillLayer);
        immediate.draw(lineLayer);
        matrices.pop();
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

    private static void addBoxQuads(VertexConsumer buf, Matrix4f mat,
            float x1, float y1, float z1, float x2, float y2, float z2,
            float r, float g, float b, float a) {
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

    private static void addBoxLines(VertexConsumer buf, Matrix4f mat,
            float x1, float y1, float z1, float x2, float y2, float z2,
            float r, float g, float b, float a) {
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

    private static void addLine(VertexConsumer buf, Matrix4f mat,
            float x1, float y1, float z1, float x2, float y2, float z2,
            float r, float g, float b, float a) {
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
    }
}
