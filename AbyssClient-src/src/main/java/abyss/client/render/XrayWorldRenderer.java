package abyss.client.render;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class XrayWorldRenderer {
    private static final int RADIUS_XZ = 14;
    private static final int RADIUS_Y = 8;
    private static final int MAX_BLOCKS = 96;
    private static boolean registered = false;

    public static void register() {
        registered = true;
    }

    public static boolean isRegistered() {
        return registered;
    }

    private static boolean isXrayEnabled() {
        ModuleManager mm = ModuleManager.getInstance();
        if (mm == null) return false;
        for (Module m : mm.getModules()) {
            if (m != null && "Xray".equalsIgnoreCase(m.getName())) {
                return m.isEnabled();
            }
        }
        return false;
    }

    private static boolean isTargetOre(BlockState state) {
        if (state == null || state.isAir()) return false;
        return state.isOf(Blocks.DIAMOND_ORE)
            || state.isOf(Blocks.DEEPSLATE_DIAMOND_ORE)
            || state.isOf(Blocks.EMERALD_ORE)
            || state.isOf(Blocks.DEEPSLATE_EMERALD_ORE)
            || state.isOf(Blocks.GOLD_ORE)
            || state.isOf(Blocks.DEEPSLATE_GOLD_ORE)
            || state.isOf(Blocks.ANCIENT_DEBRIS);
    }

    private static float[] colorForOre(BlockState state) {
        if (state.isOf(Blocks.DIAMOND_ORE) || state.isOf(Blocks.DEEPSLATE_DIAMOND_ORE)) {
            return new float[]{0.12f, 0.88f, 1.0f, 0.24f};
        }
        if (state.isOf(Blocks.EMERALD_ORE) || state.isOf(Blocks.DEEPSLATE_EMERALD_ORE)) {
            return new float[]{0.15f, 1.0f, 0.45f, 0.24f};
        }
        if (state.isOf(Blocks.GOLD_ORE) || state.isOf(Blocks.DEEPSLATE_GOLD_ORE)) {
            return new float[]{1.0f, 0.82f, 0.15f, 0.24f};
        }
        return new float[]{0.95f, 0.30f, 0.65f, 0.26f};
    }

    public static void renderTranslucentOres(MinecraftClient mc, Object xrayModule) {
        if (mc == null || mc.world == null || mc.player == null) return;
        if (xrayModule instanceof Module mod) {
            if (!mod.isEnabled()) return;
        } else if (!isXrayEnabled()) {
            return;
        }
        Camera cam = mc.gameRenderer != null ? mc.gameRenderer.getCamera() : null;
        if (cam == null) return;
        render(new MatrixStack(), cam);
    }

    public static void render(MatrixStack matrices, Camera camera) {
        if (!isXrayEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.world == null || mc.player == null || camera == null || matrices == null) return;

        BlockPos origin = mc.player.getBlockPos();
        List<BlockPos> found = new ArrayList<>();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        outer:
        for (int dx = -RADIUS_XZ; dx <= RADIUS_XZ; dx++) {
            for (int dy = -RADIUS_Y; dy <= RADIUS_Y; dy++) {
                for (int dz = -RADIUS_XZ; dz <= RADIUS_XZ; dz++) {
                    mutable.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    BlockState state = mc.world.getBlockState(mutable);
                    if (isTargetOre(state)) {
                        found.add(mutable.toImmutable());
                        if (found.size() >= MAX_BLOCKS) break outer;
                    }
                }
            }
        }

        if (found.isEmpty()) return;

        Vec3d cameraPos = camera.getCameraPos();
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer vertices = immediate.getBuffer(RenderLayers.debugFilledBox());

        for (BlockPos pos : found) {
            BlockState state = mc.world.getBlockState(pos);
            if (!isTargetOre(state)) continue;
            float[] rgba = colorForOre(state);

            double x1 = pos.getX() - cameraPos.x;
            double y1 = pos.getY() - cameraPos.y;
            double z1 = pos.getZ() - cameraPos.z;
            addBoxQuads(vertices, matrices.peek().getPositionMatrix(),
                (float) x1, (float) y1, (float) z1,
                (float) (x1 + 1.0), (float) (y1 + 1.0), (float) (z1 + 1.0),
                rgba[0], rgba[1], rgba[2], rgba[3]);
        }

        immediate.draw(RenderLayers.debugFilledBox());
    }
    private static void addBoxQuads(VertexConsumer vertices, org.joml.Matrix4f matrix,
            float x1, float y1, float z1, float x2, float y2, float z2,
            float red, float green, float blue, float alpha) {
        vertices.vertex(matrix, x1, y1, z1).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y1, z1).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y1, z2).color(red, green, blue, alpha);
        vertices.vertex(matrix, x1, y1, z2).color(red, green, blue, alpha);

        vertices.vertex(matrix, x1, y2, z2).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y2, z2).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y2, z1).color(red, green, blue, alpha);
        vertices.vertex(matrix, x1, y2, z1).color(red, green, blue, alpha);

        vertices.vertex(matrix, x1, y1, z1).color(red, green, blue, alpha);
        vertices.vertex(matrix, x1, y2, z1).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y2, z1).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y1, z1).color(red, green, blue, alpha);

        vertices.vertex(matrix, x1, y1, z2).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y1, z2).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y2, z2).color(red, green, blue, alpha);
        vertices.vertex(matrix, x1, y2, z2).color(red, green, blue, alpha);

        vertices.vertex(matrix, x1, y1, z1).color(red, green, blue, alpha);
        vertices.vertex(matrix, x1, y1, z2).color(red, green, blue, alpha);
        vertices.vertex(matrix, x1, y2, z2).color(red, green, blue, alpha);
        vertices.vertex(matrix, x1, y2, z1).color(red, green, blue, alpha);

        vertices.vertex(matrix, x2, y1, z2).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y1, z1).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y2, z1).color(red, green, blue, alpha);
        vertices.vertex(matrix, x2, y2, z2).color(red, green, blue, alpha);
    }

}
