package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;

public class MobESP extends Module {
    private static boolean registered = false;

    public MobESP() {
        super("MobESP", "Renders red boxes around hostile mobs on WorldRenderEvents.AFTER_ENTITIES", Category.ESP);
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

            for (Entity entity : mc.world.getEntities()) {
                if ((entity instanceof HostileEntity || entity instanceof Monster) && entity.isAlive()) {
                    VertexRendering.drawOutline(matrices, vc, VoxelShapes.cuboid(entity.getBoundingBox()), 0.0, 0.0, 0.0, 0xFFFF2626, 1.5f);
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
