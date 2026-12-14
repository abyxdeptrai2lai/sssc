package abyss.client.render;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.module.pack.Xray;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class XrayWorldRenderer {
    private static boolean registered;

    public static void register() { registered = true; }
    public static boolean isRegistered() { return registered; }

    private static Xray activeXray() {
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module instanceof Xray xray && module.isEnabled()) return xray;
        }
        return null;
    }

    public static void renderTranslucentOres(MinecraftClient mc, Object xrayModule) {
        if (mc == null || mc.world == null || mc.player == null) return;
        if (xrayModule instanceof Module module && !module.isEnabled()) return;
        Camera camera = mc.gameRenderer != null ? mc.gameRenderer.getCamera() : null;
        if (camera != null) render(new MatrixStack(), camera);
    }

    public static void render(MatrixStack matrices, Camera camera) {
        Xray xray = activeXray();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (xray == null || mc == null || mc.world == null || camera == null || matrices == null) return;

        // The scanner updates this immutable-position list in small tick batches.
        List<BlockPos> found = xray.getFoundOres();
        if (found.isEmpty()) return;

        Vec3d camPos = camera.getPos();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // ThroughWalls must bypass the depth buffer; otherwise ore boxes behind
        // terrain are discarded and Xray appears to work only when ores are exposed.
        if (xray.throughWalls) {
            RenderSystem.disableDepthTest();
        } else {
            RenderSystem.enableDepthTest();
        }
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int drawn = 0;
        for (BlockPos pos : found) {
            Block block = mc.world.getBlockState(pos).getBlock();
            if (!xray.isTargetOre(block)) continue;
            float[] rgb = colorForOre(block);
            float x1 = (float)(pos.getX() - camPos.x);
            float y1 = (float)(pos.getY() - camPos.y);
            float z1 = (float)(pos.getZ() - camPos.z);
            addBoxQuads(buffer, mat, x1, y1, z1, x1 + 1, y1 + 1, z1 + 1, rgb[0], rgb[1], rgb[2], 0.24f);
            drawn++;
        }

        if (drawn > 0) BufferRenderer.drawWithGlobalProgram(buffer.end());
        else buffer.end();

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static float[] colorForOre(Block block) {
        if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) return new float[]{0.12f, 0.88f, 1.0f};
        if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) return new float[]{0.15f, 1.0f, 0.45f};
        if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE) return new float[]{1.0f, 0.82f, 0.15f};
        if (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE) return new float[]{0.45f, 0.45f, 0.50f};
        if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) return new float[]{0.90f, 0.92f, 0.95f};
        if (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE) return new float[]{0.20f, 0.40f, 1.0f};
        if (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE) return new float[]{1.0f, 0.15f, 0.20f};
        if (block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE) return new float[]{0.85f, 0.45f, 0.20f};
        return new float[]{0.95f, 0.30f, 0.65f};
    }

    private static void addBoxQuads(BufferBuilder buf, Matrix4f m,
        float x1, float y1, float z1, float x2, float y2, float z2,
        float r, float g, float b, float a) {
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
