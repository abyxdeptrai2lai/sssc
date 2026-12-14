package abyss.client.mixin;

import abyss.client.module.pack.TimeChanger;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WorldMixin {
    @Inject(method = "getTimeOfDay", at = @At("RETURN"), cancellable = true, require = 0)
    private void abyss$getTimeOfDay(CallbackInfoReturnable<Long> cir) {
        TimeChanger module = TimeChanger.getInstance();
        if (module != null && module.isEnabled()) {
            cir.setReturnValue(module.getClientTime());
        }
    }
}
