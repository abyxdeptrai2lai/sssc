package abyss.client.mixin;

import abyss.client.modules.impl.ArmorHUD;
import abyss.client.modules.impl.TargetHUD;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void abyss$renderHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (TargetHUD.isActive() || ArmorHUD.isActive()) {
            context.drawText(net.minecraft.client.MinecraftClient.getInstance().textRenderer, "Abyss HUD", 6, 6, 0xFFFF1493, true);
        }
    }
}
