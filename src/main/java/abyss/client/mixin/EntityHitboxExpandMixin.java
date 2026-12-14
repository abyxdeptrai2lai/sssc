package abyss.client.mixin;

import abyss.client.module.pack.HitboxExpand;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityHitboxExpandMixin {
    @Inject(method = "getTargetingMargin()F", at = @At("RETURN"), cancellable = true, require = 0)
    private void abyss$expandTargetingMargin(CallbackInfoReturnable<Float> cir) {
        float extra = HitboxExpand.getExpansionFor((Entity)(Object)this);
        if (extra > 0.0f) cir.setReturnValue(cir.getReturnValueF() + extra);
    }
}
