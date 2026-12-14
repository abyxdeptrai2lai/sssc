package abyss.client.mixin;

import abyss.client.module.pack.FastBreak;
import net.minecraft.block.AbstractBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class FastBreakBlockStateMixin {
    @Inject(
        method = "calcBlockBreakingDelta(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)F",
        at = @At("RETURN"),
        cancellable = true,
        require = 0
    )
    private void abyss$applyFastBreak(PlayerEntity player, BlockView world, BlockPos pos,
                                      CallbackInfoReturnable<Float> cir) {
        if (player == null || player.getAbilities().creativeMode) return;
        cir.setReturnValue(FastBreak.applyBreakSpeed(cir.getReturnValueF()));
    }
}
