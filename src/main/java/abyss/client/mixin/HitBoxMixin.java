package abyss.client.mixin;

import abyss.client.module.pack.HitBox;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class HitBoxMixin {
    @Inject(method = "getBoundingBox", at = @At("RETURN"), cancellable = true)
    private void abyss$expandHitbox(CallbackInfoReturnable<Box> cir) {
        cir.setReturnValue(HitBox.expand((Entity) (Object) this, cir.getReturnValue()));
    }
}
