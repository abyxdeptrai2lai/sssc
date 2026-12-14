package abyss.client.util;

import abyss.client.render.AbyssEspRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class AbyssRuntimeHooks {
    private static boolean renderingWorld = false;

    public static void onRenderWorld(float tickDelta) {
        if (renderingWorld) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;

        renderingWorld = true;
        try {
            var camera = mc.gameRenderer.getCamera();
            Vec3d pos = camera.getPos();
            Matrix4f view = new Matrix4f().rotation(camera.getRotation())
                .translate((float) -pos.x, (float) -pos.y, (float) -pos.z);
            AbyssEspRenderer.renderAll(mc, tickDelta, view);
        } catch (Throwable ignored) {
        } finally {
            renderingWorld = false;
        }
    }

    public static void onRenderHud(DrawContext context) {
        if (context == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        abyss.client.render.AbyssHudRenderer.render(context);
    }
}
