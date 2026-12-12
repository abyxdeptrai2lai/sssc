package abyss.client.util;

import abyss.client.render.AbyssEspRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class AbyssRuntimeHooks {
    private static boolean renderingWorld = false;

    public static void onRenderWorld(float tickDelta) {
        if (renderingWorld) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;

        renderingWorld = true;
        try {
            AbyssEspRenderer.renderAll(mc, tickDelta);
        } catch (Throwable ignored) {
        } finally {
            renderingWorld = false;
        }
    }

    public static void onRenderHud(DrawContext context) {
        if (context == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
    }
}
