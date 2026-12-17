package abyss.client.mixin;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.ClickGUI;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardHandler {
    private static long abyss$lastPToggleMs = 0L;

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void abyss$onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS || input == null) return;
        int key = input.key();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;

        if (mc.currentScreen instanceof ClickGUI gui && gui.isWaitingForKeybind()) {
            if (gui.captureKeybind(key)) {
                ci.cancel();
                return;
            }
        }

        if (key == GLFW.GLFW_KEY_P) {
            long now = System.currentTimeMillis();
            if (now - abyss$lastPToggleMs < 250L) return;
            abyss$lastPToggleMs = now;

            if (mc.currentScreen == null) {
                ClickGUI.markOpenedNow();
                mc.setScreen(new ClickGUI());
            } else if (mc.currentScreen instanceof ClickGUI) {
                mc.setScreen(null);
            }
            return;
        }

        if (mc.currentScreen != null) return;

        for (Module mod : ModuleManager.getInstance().getModules()) {
            int bound = ClickGUI.getKeybindFor(mod);
            if (bound <= 0) bound = mod.getKey();
            if (bound > 0 && bound == key) {
                mod.toggle();
            }
        }
    }
}
