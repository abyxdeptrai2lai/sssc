package abyss.client.mixin;

import abyss.client.module.pack.Timer;
import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderTickCounter.Dynamic.class)
public abstract class RenderTickCounterMixin {
    @Shadow @Final @Mutable private float tickTime;
    @Unique private float abyss$baseTickTime;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void abyss$captureBaseTickTime(float tps, long timeMillis,
                                           FloatUnaryOperator targetMillisPerTick, CallbackInfo ci) {
        abyss$baseTickTime = tickTime;
    }

    @Inject(method = "beginRenderTick(JZ)I", at = @At("HEAD"))
    private void abyss$applyTimer(long timeMillis, boolean tick, CallbackInfoReturnable<Integer> cir) {
        if (abyss$baseTickTime <= 0.0f) abyss$baseTickTime = tickTime;
        float multiplier = Timer.getMultiplier();
        tickTime = abyss$baseTickTime / Math.max(0.2f, Math.min(3.0f, multiplier));
    }
}
