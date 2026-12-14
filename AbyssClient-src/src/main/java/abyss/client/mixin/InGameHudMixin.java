package abyss.client.mixin;

import abyss.client.module.pack.ArmorHUD;
import abyss.client.module.pack.TargetHUD;
import net.minecraft.client.MinecraftClient;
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
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;

        if (TargetHUD.isActive() || ArmorHUD.isActive()) {
            context.drawTextWithShadow(mc.textRenderer, "Abyss HUD", 6, 6, 0xFFFF1493);
        }
    }
}
