package abyss.client.mixin;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class LowFireOverlayMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void abyss$lowerFire(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Sprite sprite, CallbackInfo ci) {
        ModuleManager mm = ModuleManager.getInstance();
        if (mm == null || matrices == null) return;
        for (Module m : mm.getModules()) {
            if (m != null && "LowFire".equalsIgnoreCase(m.getName()) && m.isEnabled()) {
                matrices.translate(0.0f, -0.28f, 0.0f);
                return;
            }
        }
    }
}
