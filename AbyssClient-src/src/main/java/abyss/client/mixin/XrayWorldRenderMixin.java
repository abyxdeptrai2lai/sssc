package abyss.client.mixin;

import abyss.client.render.AbyssEspRenderer;
import abyss.client.util.AbyssRuntimeHooks;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.memory.ObjectAllocator;
import net.minecraft.client.render.WorldRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class XrayWorldRenderMixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void abyss$onRenderWorld(ObjectAllocator allocator, RenderTickCounter tickCounter, boolean renderBlockOutline, Camera camera, org.joml.Matrix4f positionMatrix, org.joml.Matrix4f basicProjectionMatrix, org.joml.Matrix4f projectionMatrix, GpuBufferSlice fogBuffer, Vector4f fogColor, boolean renderSky, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null && mc.world != null) {
            float delta = tickCounter != null ? tickCounter.getTickProgress(false) : 1.0f;
            AbyssRuntimeHooks.onRenderWorld(delta);
            AbyssEspRenderer.renderAll(mc, delta);
        }
    }
}
