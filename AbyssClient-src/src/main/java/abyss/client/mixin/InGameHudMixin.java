package abyss.client.mixin;

import abyss.client.module.pack.ArmorHUD;
import abyss.client.module.pack.TargetHUD;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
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

        if (ArmorHUD.isActive()) {
            renderArmorHud(context, mc);
        }
        if (TargetHUD.isActive()) {
            renderTargetHud(context, mc);
        }
    }

    private void renderArmorHud(DrawContext context, MinecraftClient mc) {
        ArmorHUD module = ArmorHUD.getInstance();
        if (module == null) return;

        int index = 0;
        for (ItemStack stack : mc.player.getArmorItems()) {
            if (stack.isEmpty()) continue;

            int x = module.verticalLayout() ? 8 : 8 + index * 22;
            int y = module.verticalLayout() ? 18 + index * 22 : 18;
            context.drawItem(stack, x, y);

            if (module.showDurability() && stack.isDamageable()) {
                int remaining = Math.max(0, 100 - (stack.getDamage() * 100 / stack.getMaxDamage()));
                context.drawTextWithShadow(mc.textRenderer, remaining + "%", x, y + 17, remaining <= 20 ? 0xFFFF5555 : 0xFFFFFFFF);
            }
            index++;
        }
    }

    private void renderTargetHud(DrawContext context, MinecraftClient mc) {
        TargetHUD module = TargetHUD.getInstance();
        if (module == null || !(mc.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)) return;

        int x = module.getHudX();
        int y = module.getHudY();
        int width = 150;
        context.fill(x, y, x + width, y + 38, 0xB0101420);
        context.drawTextWithShadow(mc.textRenderer, target.getName(), x + 6, y + 5, 0xFFFFFFFF);

        if (module.showHealthBar()) {
            float maxHealth = Math.max(1.0F, target.getMaxHealth());
            float healthRatio = Math.max(0.0F, Math.min(1.0F, target.getHealth() / maxHealth));
            context.fill(x + 6, y + 19, x + width - 6, y + 25, 0xFF442222);
            context.fill(x + 6, y + 19, x + 6 + (int)((width - 12) * healthRatio), y + 25, 0xFF55CC66);
            context.drawTextWithShadow(mc.textRenderer,
                String.format(java.util.Locale.ROOT, "%.1f HP", target.getHealth()),
                x + 6, y + 27, 0xFFFFFFFF);
        } else if (module.showDistance()) {
            context.drawTextWithShadow(mc.textRenderer,
                String.format(java.util.Locale.ROOT, "%.1fm", mc.player.distanceTo(target)),
                x + 6, y + 21, 0xFFFFFFFF);
        }
    }
}
