package abyss.client.mixin;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCrystalEntityRenderer.class)
public class NoCrystalAnimMixin {
    @Inject(
        method = "updateRenderState(Lnet/minecraft/entity/decoration/EndCrystalEntity;Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;F)V",
        at = @At("HEAD")
    )
    private void abyss$freezeCrystalAnim(
        EndCrystalEntity crystal,
        EndCrystalEntityRenderState renderState,
        float tickDelta,
        CallbackInfo ci
    ) {
        ModuleManager mm = ModuleManager.getInstance();
        if (mm == null || crystal == null) return;
        for (Module m : mm.getModules()) {
            if (m != null && "NoCrystalAnim".equalsIgnoreCase(m.getName()) && m.isEnabled()) {
                crystal.endCrystalAge = 0;
                return;
            }
        }
    }
}
