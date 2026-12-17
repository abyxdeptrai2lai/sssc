package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Tracers extends Module {
    private static boolean registered = false;

    public Tracers() {
        super("Tracers", "Draws tracer lines from crosshair center to entities", Category.ESP);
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
            Vector3f look = camera.getHorizontalPlane().cross(camera.getVerticalPlane()).normalize();
            // Vector huong nhin chuan tu camera ra tam crosshair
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
                Vec3d end = entity.getBoundingBox().getCenter();
                float r = entity instanceof PlayerEntity ? 0.1f : 1.0f;
                float g = entity instanceof PlayerEntity ? 1.0f : 0.25f;
                float b = entity instanceof PlayerEntity ? 0.2f : 0.25f;
                vc.vertex(mat, (float) start.x, (float) start.y, (float) start.z).color(r, g, b, 0.9f);
                vc.vertex(mat, (float) end.x, (float) end.y, (float) end.z).color(r, g, b, 0.9f);
            }

            immediate.draw(RenderLayer.getDebugLineStrip(1.5));
            matrices.pop();
        });
    }

    @Override
    public void onTick() {
    }
}
