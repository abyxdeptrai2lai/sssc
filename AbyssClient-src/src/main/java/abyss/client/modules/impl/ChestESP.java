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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.chunk.WorldChunk;

public class ChestESP extends Module {
    private static boolean registered = false;

    public ChestESP() {
        super("ChestESP", "Renders yellow boxes around chests on WorldRenderEvents.AFTER_ENTITIES", Category.ESP);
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
            matrices.push();
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);

            int cx = mc.player.getChunkPos().x;
            int cz = mc.player.getChunkPos().z;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    WorldChunk chunk = mc.world.getChunk(cx + dx, cz + dz);
                    if (chunk == null) continue;
                    for (BlockEntity be : chunk.getBlockEntities().values()) {
                        if (be instanceof ChestBlockEntity) {
                            VertexRendering.drawOutline(matrices, vc, VoxelShapes.cuboid(new Box(be.getPos())), 0.0, 0.0, 0.0, 0xFFFFE01A, 1.5f);
                        }
                    }
                }
            }

            immediate.draw(RenderLayers.lines());
            matrices.pop();
        });
    }

    @Override
    public void onTick() {
    }
}
