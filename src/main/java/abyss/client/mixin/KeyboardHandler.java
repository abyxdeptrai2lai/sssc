package abyss.client.mixin;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.ClickGUI;
import abyss.client.util.ClientConfig;
import net.minecraft.client.Keyboard;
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
    private void abyss$onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;

        // The P hotkey only opens the menu from gameplay. Cancelling this input
        // stops the same P event from leaking into Screen.charTyped/search.
        if (key == GLFW.GLFW_KEY_P && mc.currentScreen == null) {
            long now = System.currentTimeMillis();
            if (now - abyss$lastPToggleMs < 250L) {
                ci.cancel();
                return;
            }
            abyss$lastPToggleMs = now;
            ClickGUI.markOpenedNow();
            mc.setScreen(new ClickGUI());
            ci.cancel();
            return;
        }

        // When the menu is open, P is a normal search character (only if the
        // search box is focused). ESC closes the menu.
        if (mc.currentScreen != null) return;

        for (Module module : ModuleManager.getInstance().getModules()) {
            int bound = ClickGUI.getKeybindFor(module.getName());
            if (bound > 0 && bound == key) {
                module.toggle();
                ClientConfig.save();
            }
        }
    }
}
