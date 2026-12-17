package abyss.client.mixin;

import abyss.client.render.AbyssEspRenderer;
import abyss.client.util.AbyssRuntimeHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class XrayWorldRenderMixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void abyss$onRenderWorld(RenderTickCounter tickCounter, boolean renderBlockOutline, net.minecraft.client.render.Camera camera, net.minecraft.client.render.GameRenderer gameRenderer, net.minecraft.client.render.LightmapTextureManager lightmapTextureManager, org.joml.Matrix4f matrix4f, org.joml.Matrix4f matrix4f2, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null && mc.world != null) {
            float delta = tickCounter != null ? tickCounter.getTickProgress(false) : 1.0f;
            AbyssRuntimeHooks.onRenderWorld(delta);
            AbyssEspRenderer.renderAll(mc, delta);
        }
    }
}
