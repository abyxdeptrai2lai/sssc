package abyss.client.mixin;

import abyss.client.module.pack.Nametags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "hasLabel", at = @At("RETURN"), cancellable = true, require = 0)
    private void abyss$forceNametag(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Nametags module = null;
        for (abyss.client.module.Module candidate : abyss.client.module.ModuleManager.getInstance().getModules()) {
            if (candidate instanceof Nametags nametags && candidate.isEnabled()) {
                module = nametags;
                break;
            }
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        if (module == null || mc == null || mc.player == null || entity == null
                || entity == mc.player || !(entity instanceof LivingEntity)
                || !entity.isAlive()) {
            return;
        }

        double range = module.getMaxTagDistance();
        if (mc.player.squaredDistanceTo(entity) <= range * range) {
            cir.setReturnValue(true);
        }
    }
}
