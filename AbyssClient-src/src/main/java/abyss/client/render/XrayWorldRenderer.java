package abyss.client.render;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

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
                    BlockState st = mc.world.getBlockState(mutable);
                    if (isTargetOre(st)) {
                        found.add(mutable.toImmutable());
                        if (found.size() >= MAX_BLOCKS) break outer;
                    }
                }
            }
        }

        if (found.isEmpty()) return;

        Vec3d camPos = camera.getCameraPos();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        for (BlockPos pos : found) {
            BlockState st = mc.world.getBlockState(pos);
            if (!isTargetOre(st)) continue;
            float[] rgba = colorForOre(st);

            float x1 = (float) (pos.getX() - camPos.x);
            float y1 = (float) (pos.getY() - camPos.y);
            float z1 = (float) (pos.getZ() - camPos.z);
            float x2 = x1 + 1.0f;
            float y2 = y1 + 1.0f;
            float z2 = z1 + 1.0f;

            addBoxQuads(buffer, mat, x1, y1, z1, x2, y2, z2, rgba[0], rgba[1], rgba[2], rgba[3]);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void addBoxQuads(
        BufferBuilder buf, Matrix4f m,
        float x1, float y1, float z1,
        float x2, float y2, float z2,
        float r, float g, float b, float a
    ) {
        buf.vertex(m, x1, y1, z1).color(r, g, b, a);
        buf.vertex(m, x2, y1, z1).color(r, g, b, a);
        buf.vertex(m, x2, y1, z2).color(r, g, b, a);
        buf.vertex(m, x1, y1, z2).color(r, g, b, a);

        buf.vertex(m, x1, y2, z2).color(r, g, b, a);
        buf.vertex(m, x2, y2, z2).color(r, g, b, a);
        buf.vertex(m, x2, y2, z1).color(r, g, b, a);
        buf.vertex(m, x1, y2, z1).color(r, g, b, a);

        buf.vertex(m, x2, y1, z1).color(r, g, b, a);
        buf.vertex(m, x1, y1, z1).color(r, g, b, a);
        buf.vertex(m, x1, y2, z1).color(r, g, b, a);
        buf.vertex(m, x2, y2, z1).color(r, g, b, a);

        buf.vertex(m, x1, y1, z2).color(r, g, b, a);
        buf.vertex(m, x2, y1, z2).color(r, g, b, a);
        buf.vertex(m, x2, y2, z2).color(r, g, b, a);
        buf.vertex(m, x1, y2, z2).color(r, g, b, a);

        buf.vertex(m, x1, y1, z1).color(r, g, b, a);
        buf.vertex(m, x1, y1, z2).color(r, g, b, a);
        buf.vertex(m, x1, y2, z2).color(r, g, b, a);
        buf.vertex(m, x1, y2, z1).color(r, g, b, a);

        buf.vertex(m, x2, y1, z2).color(r, g, b, a);
        buf.vertex(m, x2, y1, z1).color(r, g, b, a);
        buf.vertex(m, x2, y2, z1).color(r, g, b, a);
        buf.vertex(m, x2, y2, z2).color(r, g, b, a);
    }
}
