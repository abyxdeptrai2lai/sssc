package abyss.client.mixin;

import abyss.client.module.pack.ViewModel;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class ViewModelMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void abyss$applyViewModel(AbstractClientPlayerEntity player, float tickProgress, float pitch,
                                      Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                      MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                      CallbackInfo ci) {
        ViewModel.apply(matrices);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void abyss$restoreViewModel(AbstractClientPlayerEntity player, float tickProgress, float pitch,
                                        Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                        MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                        CallbackInfo ci) {
        // The matching push is performed only when the module is enabled.
        if (ViewModel.isActive()) matrices.pop();
    }
}
