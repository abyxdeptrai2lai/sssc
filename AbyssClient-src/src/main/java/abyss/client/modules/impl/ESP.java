package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;

public class ESP extends Module {
    private static boolean registered = false;

    public ESP() {
        super("ESP", "Renders ESP boxes and crosshair tracers on WorldRenderEvents.AFTER_ENTITIES", Category.ESP);
        registerEvents();
    }

    private void registerEvents() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!isEnabled()) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null || mc.player == null || mc.world == null) return;
            MatrixStack matrices = context.matrices();
            Camera camera = context.gameRenderer().getCamera();
            if (matrices == null || camera == null) return;

            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            VertexConsumer vc = immediate.getBuffer(RenderLayers.lines());

            Vec3d camPos = camera.getCameraPos();
            float pitchRad = (float) Math.toRadians(camera.getPitch());
            float yawRad = (float) Math.toRadians(camera.getYaw());
            float cosPitch = (float) Math.cos(pitchRad);
            Vec3d crosshairDir = new Vec3d(
                -Math.sin(yawRad) * cosPitch,
                -Math.sin(pitchRad),
                Math.cos(yawRad) * cosPitch
            ).normalize();
            Vec3d start = camPos.add(crosshairDir.multiply(0.35));

            matrices.push();
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);
            Matrix4f mat = matrices.peek().getPositionMatrix();

            for (Entity entity : mc.world.getEntities()) {
                if (entity == null || entity == mc.player || !entity.isAlive()) continue;
                Box box = entity.getBoundingBox();
                if (entity instanceof PlayerEntity) {
                    VertexRendering.drawOutline(matrices, vc, VoxelShapes.cuboid(box), 0.0, 0.0, 0.0, 0xFF1AFF33, 1.5f);
                    drawLine(vc, mat, start, box.getCenter(), 0.1f, 1.0f, 0.2f, 0.9f);
                } else if (entity instanceof HostileEntity || entity instanceof Monster) {
                    VertexRendering.drawOutline(matrices, vc, VoxelShapes.cuboid(box), 0.0, 0.0, 0.0, 0xFFFF2626, 1.5f);
                    drawLine(vc, mat, start, box.getCenter(), 1.0f, 0.15f, 0.15f, 0.9f);
                } else if (entity instanceof ItemEntity) {
                    VertexRendering.drawOutline(matrices, vc, VoxelShapes.cuboid(box), 0.0, 0.0, 0.0, 0xFFFFFFFF, 1.5f);
                    drawLine(vc, mat, start, box.getCenter(), 1.0f, 1.0f, 1.0f, 0.85f);
                }
            }

            int cx = mc.player.getChunkPos().x;
            int cz = mc.player.getChunkPos().z;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    WorldChunk chunk = mc.world.getChunk(cx + dx, cz + dz);
                    if (chunk == null) continue;
                    for (BlockEntity be : chunk.getBlockEntities().values()) {
                        if (be instanceof ChestBlockEntity) {
                            Box cb = new Box(be.getPos());
                            VertexRendering.drawOutline(matrices, vc, VoxelShapes.cuboid(cb), 0.0, 0.0, 0.0, 0xFFFFE01A, 1.5f);
                            drawLine(vc, mat, start, cb.getCenter(), 1.0f, 0.88f, 0.1f, 0.85f);
                        }
                    }
                }
            }

            immediate.draw(RenderLayers.lines());
            matrices.pop();
        });
    }

    private static void drawLine(VertexConsumer vc, Matrix4f mat, Vec3d a, Vec3d b, float r, float g, float bl, float al) {
        vc.vertex(mat, (float) a.x, (float) a.y, (float) a.z).color(r, g, bl, al);
        vc.vertex(mat, (float) b.x, (float) b.y, (float) b.z).color(r, g, bl, al);
    }

    @Override
    public void onTick() {
    }
}
