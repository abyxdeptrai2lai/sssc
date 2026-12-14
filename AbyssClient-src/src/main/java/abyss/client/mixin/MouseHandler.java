package abyss.client.mixin;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import net.minecraft.client.Mouse;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseHandler {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void abyss$onMouseButton(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS) return;
        if (button != GLFW.GLFW_MOUSE_BUTTON_MIDDLE
                && button != GLFW.GLFW_MOUSE_BUTTON_4
                && button != GLFW.GLFW_MOUSE_BUTTON_5) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null || mc.currentScreen != null) return;

        int bind = -100 - button;
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module != null && module.getKey() == bind) module.toggle();
        }
    }
}
