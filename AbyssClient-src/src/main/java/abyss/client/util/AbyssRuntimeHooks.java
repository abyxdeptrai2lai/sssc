package abyss.client.util;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.module.pack.ArrayListHUD;
import abyss.client.render.AbyssEspRenderer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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

        ArrayListHUD hud = null;
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module instanceof ArrayListHUD arrayList && arrayList.isEnabled()) {
                hud = arrayList;
                break;
            }
        }
        if (hud == null) return;

        List<Module> enabled = new ArrayList<>();
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module != null && module.isEnabled() && module != hud) enabled.add(module);
        }

        Comparator<Module> comparator;
        if (hud.sortByLength()) {
            comparator = Comparator.comparingInt((Module module) -> module.getName().length()).reversed()
                .thenComparing(Module::getName, String.CASE_INSENSITIVE_ORDER);
        } else {
            comparator = Comparator.comparing(Module::getName, String.CASE_INSENSITIVE_ORDER);
        }
        enabled.sort(comparator);

        int y = 6;
        for (Module module : enabled) {
            String name = hud.showVietnamese() ? module.getViName() : module.getName();
            if (name == null || name.isBlank()) name = module.getName();

            StringBuilder line = new StringBuilder(name);
            if (hud.showCategory()) line.append(" §7[").append(module.getCategory().name()).append("]");
            if (hud.showKeybinds() && module.getKey() > 0) line.append(" §8[").append(module.getKey()).append("]");

            String text = line.toString();
            int x = Math.max(4, context.getScaledWindowWidth() - mc.textRenderer.getWidth(text) - 6);
            context.drawTextWithShadow(mc.textRenderer, text, x, y, 0xFFFFFFFF);
            y += 10;
            if (y > context.getScaledWindowHeight() - 10) break;
        }
    }
}
