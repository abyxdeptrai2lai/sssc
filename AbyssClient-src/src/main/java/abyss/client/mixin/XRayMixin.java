package abyss.client.mixin;

import abyss.client.module.pack.XRay;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.block.BlockRenderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockRenderManager.class)
public class XRayMixin {
    @Inject(method = "renderBlock", at = @At("HEAD"), cancellable = true)
    private void abyss$hideUnselectedBlocks(BlockState state, CallbackInfo ci) {
        if (!XRay.shouldRender(state)) ci.cancel();
    }
}
