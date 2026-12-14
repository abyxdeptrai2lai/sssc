package abyss.client.mixin;

import abyss.client.module.pack.FastBreak;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class FastBreakInteractionMixin {
    @Shadow private int blockBreakingCooldown;

    @Inject(method = "updateBlockBreakingProgress", at = @At("HEAD"), require = 0)
    private void abyss$removeBreakCooldown(BlockPos pos, Direction direction,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (FastBreak.shouldRemoveCooldown()) {
            blockBreakingCooldown = 0;
        }
    }
}
