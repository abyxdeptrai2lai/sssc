package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.util.math.Vec3d;

public class MobESP extends Module {
    private static boolean registered = false;

    public MobESP() {
        super("MobESP", "Renders red boxes around hostile mobs on WorldRenderEvents.LAST", Category.ESP);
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
            VertexConsumer vc = immediate.getBuffer(RenderLayer.getDebugLineStrip(1.5));

            Vec3d camPos = camera.getCameraPos();
            matrices.push();
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);

            for (Entity entity : mc.world.getEntities()) {
                if ((entity instanceof HostileEntity || entity instanceof Monster) && entity.isAlive()) {
                    WorldRenderer.drawBox(matrices, vc, entity.getBoundingBox(), 1.0f, 0.15f, 0.15f, 1.0f);
                }
            }

            immediate.draw(RenderLayer.getDebugLineStrip(1.5));
            matrices.pop();
        });
    }

    @Override
    public void onTick() {
    }
}
