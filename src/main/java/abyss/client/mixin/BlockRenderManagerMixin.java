package abyss.client.mixin;

import abyss.client.module.pack.Xray;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockRenderManager.class)
public class BlockRenderManagerMixin {
    @Inject(method = "renderBlock", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$renderBlock(
        BlockState state,
        BlockPos pos,
        BlockRenderView world,
        MatrixStack matrices,
        VertexConsumer vertexConsumer,
        boolean cull,
        Random random,
        CallbackInfo ci
    ) {
        if (Xray.shouldHide(state)) {
            ci.cancel();
        }
    }

    /**
     * Xray removes the surrounding terrain models. The normal face-culling
     * flag would still discard ore faces because their invisible neighbours
     * are opaque. Disable face culling for selected targets while Xray is on.
     */
    @ModifyVariable(
        method = "renderBlock",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0,
        require = 0
    )
    private boolean abyss$showAllTargetFaces(boolean cull, BlockState state) {
        Xray xray = Xray.getInstance();
        if (xray != null && xray.isEnabled() && xray.throughWalls
            && state != null && xray.isTargetOre(state.getBlock())) {
            return false;
        }
        return cull;
    }
}
