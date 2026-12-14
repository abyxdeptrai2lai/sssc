package abyss.client.mixin;

import abyss.client.module.pack.FastBreak;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockState.class)
public class FastBreakBlockStateMixin {
    @Inject(method = "calcBlockBreakingDelta", at = @At("RETURN"), cancellable = true, require = 0)
    private void abyss$applyFastBreak(BlockView world, BlockPos pos, PlayerEntity player,
                                      CallbackInfoReturnable<Float> cir) {
        if (player == null || player.getAbilities().creativeMode) return;
        cir.setReturnValue(FastBreak.applyBreakSpeed(cir.getReturnValueF()));
    }
}
