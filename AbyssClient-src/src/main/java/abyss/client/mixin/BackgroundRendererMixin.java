package abyss.client.mixin;

import abyss.client.module.pack.NoOverlay;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {
    @Inject(method = "getFogModifier", at = @At("HEAD"), cancellable = true, require = 0)
    private static void abyss$hideBlindnessFog(Entity entity, float tickDelta,
            CallbackInfoReturnable<?> cir) {
        NoOverlay module = NoOverlay.getInstance();
        if (module != null && module.isEnabled() && module.hideBlindness()
                && entity instanceof LivingEntity living
                && living.hasStatusEffect(StatusEffects.BLINDNESS)) {
            cir.setReturnValue(null);
        }
    }
}
