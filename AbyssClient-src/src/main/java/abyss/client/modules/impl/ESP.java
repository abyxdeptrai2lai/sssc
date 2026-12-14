package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;

public class ESP extends Module {
    private static boolean registered = false;

    public ESP() {
        super("ESP", "Renders entity and chest ESP boxes", Category.ESP);
        registerEvents();
    }

    private void registerEvents() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.LAST.register(context -> {
            if (!isEnabled()) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null || mc.player == null || mc.world == null) return;
            MatrixStack matrices = context.matrixStack();
            Camera camera = context.camera();
            if (matrices == null || camera == null) return;

            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            VertexConsumer vc = immediate.getBuffer(RenderLayer.getLines());

            Vec3d camPos = camera.getPos();

            matrices.push();
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);
            Matrix4f mat = matrices.peek().getPositionMatrix();

            for (Entity entity : mc.world.getEntities()) {
                if (entity == null || entity == mc.player || !entity.isAlive()) continue;
                Box box = entity.getBoundingBox();
                if (entity instanceof PlayerEntity) {
                    WorldRenderer.drawBox(matrices, vc, box, 0.1f, 1.0f, 0.2f, 1.0f);
                } else if (entity instanceof HostileEntity || entity instanceof Monster) {
                    WorldRenderer.drawBox(matrices, vc, box, 1.0f, 0.15f, 0.15f, 1.0f);
                } else if (entity instanceof PassiveEntity) {
                    WorldRenderer.drawBox(matrices, vc, box, 0.20f, 0.85f, 1.0f, 1.0f);
                } else if (entity instanceof ItemEntity) {
                    WorldRenderer.drawBox(matrices, vc, box, 1.0f, 1.0f, 1.0f, 1.0f);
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
                            WorldRenderer.drawBox(matrices, vc, cb, 1.0f, 0.88f, 0.1f, 1.0f);
                        }
                    }
                }
            }

            immediate.draw(RenderLayer.getLines());
            matrices.pop();
        });
    }

    @Override
    public void onTick() {
    }
}
