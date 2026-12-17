package abyss.client.mixin;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.ClickGUI;
import abyss.client.util.ClientConfig;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardHandler {
    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void abyss$onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS || input == null) return;
        int key = input.key();

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;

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
