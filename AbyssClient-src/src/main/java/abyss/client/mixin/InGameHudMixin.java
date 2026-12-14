package abyss.client.mixin;

import abyss.client.module.pack.ArmorHUD;
import abyss.client.module.pack.NoOverlay;
import abyss.client.module.pack.TargetHUD;
import abyss.client.module.pack.TPSMeter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Shadow @Final private static Identifier PUMPKIN_BLUR;

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void abyss$renderHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null) return;
        if (ArmorHUD.isActive()) renderArmorHud(context, mc);
        if (TargetHUD.isActive()) renderTargetHud(context, mc);
        renderTpsHud(context, mc);
    }

    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$hidePumpkin(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
        NoOverlay module = NoOverlay.getInstance();
        if (module != null && module.isEnabled() && module.hidePumpkin()
                && PUMPKIN_BLUR != null && PUMPKIN_BLUR.equals(texture)) {
            ci.cancel();
        }
    }

    private void renderTpsHud(DrawContext context, MinecraftClient mc) {
        for (abyss.client.module.Module module : abyss.client.module.ModuleManager.getInstance().getModules()) {
            if (!(module instanceof TPSMeter meter) || !meter.isEnabled() || !meter.showInHud()) continue;
            String line = String.format(java.util.Locale.ROOT, "TPS %.1f", meter.getMeasuredTps());
            if (meter.showPing()) {
                int ping = meter.getPing();
                line += ping >= 0 ? " | " + ping + "ms" : " | --ms";
            }
            context.drawTextWithShadow(mc.textRenderer, line, 8, 8, 0xFFFFFFFF);
            break;
        }
    }

    private void renderArmorHud(DrawContext context, MinecraftClient mc) {
        ArmorHUD module = ArmorHUD.getInstance();
        if (module == null) return;
        int index = 0;
        for (ItemStack stack : mc.player.getArmorItems()) {
            if (stack.isEmpty()) { index++; continue; }
            int x = module.verticalLayout() ? 8 : 8 + index * 22;
            int y = module.verticalLayout() ? 18 + index * 22 : 18;
            context.drawItem(stack, x, y);
            if (module.showDurability() && stack.isDamageable()) {
                int remaining = Math.max(0, 100 - stack.getDamage() * 100 / stack.getMaxDamage());
                int color = module.warnLowDurability() && remaining <= 20 ? 0xFFFF5555 : 0xFFFFFFFF;
                context.drawTextWithShadow(mc.textRenderer, remaining + "%", x, y + 17, color);
            }
            index++;
        }
    }

    private void renderTargetHud(DrawContext context, MinecraftClient mc) {
        TargetHUD module = TargetHUD.getInstance();
        if (module == null || !(mc.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target) || target == mc.player) return;

        int x = module.getHudX();
        int y = module.getHudY();
        int width = 150;
        int height = 38;
        context.fill(x, y, x + width, y + height, 0xB0101420);
        context.drawTextWithShadow(mc.textRenderer, target.getName(), x + 6, y + 5, 0xFFFFFFFF);

        if (module.showArmor()) {
            int armorX = x + width - 22;
            for (ItemStack stack : target.getArmorItems()) {
                if (stack.isEmpty()) continue;
                context.drawItem(stack, armorX, y + 2);
                armorX -= 18;
            }
        }
        if (module.showHealthBar()) {
            float maxHealth = Math.max(1.0F, target.getMaxHealth());
            float ratio = Math.max(0.0F, Math.min(1.0F, target.getHealth() / maxHealth));
            context.fill(x + 6, y + 19, x + width - 6, y + 25, 0xFF442222);
            context.fill(x + 6, y + 19, x + 6 + (int)((width - 12) * ratio), y + 25, 0xFF55CC66);
            context.drawTextWithShadow(mc.textRenderer,
                String.format(java.util.Locale.ROOT, "%.1f HP", target.getHealth()),
                x + 6, y + 27, 0xFFFFFFFF);
        }
        if (module.showDistance()) {
            String distance = String.format(java.util.Locale.ROOT, "%.1fm", mc.player.distanceTo(target));
            context.drawTextWithShadow(mc.textRenderer, distance, x + width - mc.textRenderer.getWidth(distance) - 6,
                y + 27, 0xFFCCCCCC);
        }
    }
}
