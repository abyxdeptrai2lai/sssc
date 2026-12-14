package abyss.client.mixin;

import abyss.client.module.pack.Xray;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sodium's chunk mesher bypasses BlockRenderManagerMixin. This hook mirrors
 * the Xray block filter in Sodium's occlusion cache for both legacy and
 * current Sodium package names. No Sodium classes are linked at compile time.
 */
@Pseudo
@Mixin(
    targets = {
        "me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache",
        "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache"
    },
    remap = false
)
public abstract class SodiumBlockOcclusionCacheMixin {
    @Inject(method = "shouldDrawSide", at = @At("RETURN"), cancellable = true, require = 0)
    private void abyss$filterXrayBlockFaces(
        BlockState state,
        BlockView world,
        BlockPos pos,
        Direction direction,
        CallbackInfoReturnable<Boolean> cir
    ) {
        Xray xray = Xray.getInstance();
        if (xray != null && xray.isEnabled() && xray.throughWalls && state != null) {
            cir.setReturnValue(!Xray.shouldHide(state));
        }
    }
}
