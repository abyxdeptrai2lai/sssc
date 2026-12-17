package abyss.client.mixin;

import abyss.client.module.pack.ViewModelV2;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), require = 0)
    private void abyss$viewModelPush(
            AbstractClientPlayerEntity player,
            float tickProgress,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            CallbackInfo ci) {
        ViewModelV2 module = ViewModelV2.getInstance();
        if (module == null || !module.isEnabled()) return;
        matrices.push();
        module.applyTransform(matrices, hand, player.isUsingItem());
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"), require = 0)
    private void abyss$viewModelPop(
            AbstractClientPlayerEntity player,
            float tickProgress,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            CallbackInfo ci) {
        ViewModelV2 module = ViewModelV2.getInstance();
        if (module == null || !module.isEnabled()) return;
        matrices.pop();
    }
}
