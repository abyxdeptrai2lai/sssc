package abyss.client.render;

import abyss.client.module.Module;
import abyss.client.module.pack.TotemPopCount;
import abyss.client.ui.ClickGUI;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;
import abyss.client.util.AbyssModuleRuntime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;

public final class AbyssHudRenderer {
    private AbyssHudRenderer() {}

    public static void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (context == null || mc == null || mc.player == null || mc.world == null) return;
        ModuleManager manager = ModuleManager.getInstance();
        if (manager == null) return;

        Module armor = find(manager, "ArmorHUD");
        Module array = find(manager, "ArrayListHUD");
        Module targetHud = find(manager, "TargetHUD");
        Module waypoints = find(manager, "Waypoints");

        if (armor != null && armor.isEnabled()) renderArmor(context, mc, armor);
        if (array != null && array.isEnabled()) renderArrayList(context, mc, manager, array);
        Module tps = find(manager, "TPSMeter");
        if (tps != null && tps.isEnabled() && settingBool(tps, "ShowInHud", true)) {
            String tpsLine = abyss.client.module.pack.TPSMeter.getHudLine(mc);
            if (!tpsLine.isEmpty()) context.drawText(mc.textRenderer, tpsLine, 6, 52, 0xFFAAFFAA, true);
        }
        if (targetHud != null && targetHud.isEnabled()) renderTarget(context, mc, targetHud);
        if (waypoints != null && waypoints.isEnabled() && settingBool(waypoints, "ShowCoords", true)) {
            String coords = String.format(java.util.Locale.ROOT, "XYZ %.1f / %.1f / %.1f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ());
            context.drawText(mc.textRenderer, coords, 6, mc.getWindow().getScaledHeight() - 14, 0xFFE8E8E8, true);
            if (settingBool(waypoints, "AutoDeathWaypoint", true)) {
                net.minecraft.util.math.Vec3d death = AbyssModuleRuntime.getDeathWaypoint();
                if (death != null) {
                    String marker = String.format(java.util.Locale.ROOT, "Death %.1f / %.1f / %.1f", death.x, death.y, death.z);
                    context.drawText(mc.textRenderer, marker, 6, mc.getWindow().getScaledHeight() - 26, 0xFFFFAA55, true);
                }
            }
        }
    }

    private static void renderArmor(DrawContext context, MinecraftClient mc, Module module) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        boolean vertical = "Vertical".equalsIgnoreCase(settingMode(module, "Orientation", "Horizontal"))
            || !settingBool(module, "HorizontalLayout", true);
        int x = 8;
        int y = 28;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (stack.isEmpty()) {
                if (vertical) y += 38; else x += 22;
                continue;
            }
            context.drawItem(stack, x, y);
            if ((settingBool(module, "ShowDurability", true)
                    && settingBool(module, "ShowDurabilityPct", true)) && stack.getMaxDamage() > 0) {
                int remaining = Math.max(0, 100 - (stack.getDamage() * 100 / stack.getMaxDamage()));
                int color = settingBool(module, "WarnLowDurability", true) && remaining <= 20
                    ? 0xFFFF5555 : 0xFF55FF55;
                context.drawText(mc.textRenderer, remaining + "%", x - 1, y + 18, color, true);
            }
            if (vertical) y += 38; else x += 22;
        }
    }

    private static void renderArrayList(DrawContext context, MinecraftClient mc, ModuleManager manager, Module module) {
        List<Module> enabled = new ArrayList<>();
        for (Module candidate : manager.getModules()) {
            if (candidate != null && candidate.isEnabled() && candidate != module) enabled.add(candidate);
        }
        Setting order = module.getSetting("SortOrder");
        boolean sortByLength = settingBool(module, "SortByLength", true);
        if ((order != null && "Alphabetical".equalsIgnoreCase(order.getMode())) || !sortByLength) {
            enabled.sort(Comparator.comparing(Module::getName, String.CASE_INSENSITIVE_ORDER));
        } else {
            enabled.sort(Comparator.comparingInt((Module m) -> mc.textRenderer.getWidth(displayName(m, module))).reversed());
        }

        int y = 8;
        int screenWidth = mc.getWindow().getScaledWidth();
        for (Module active : enabled) {
            String text = displayName(active, module);
            if (settingBool(module, "ShowCategory", false)) text += " [" + active.getCategory().name() + "]";
            if (settingBool(module, "ShowKeybinds", true)) {
                int key = ClickGUI.getKeybindFor(active.getName());
                if (key > 0) text += " [" + key + "]";
            }
            int x = screenWidth - mc.textRenderer.getWidth(text) - 8;
            context.drawText(mc.textRenderer, text, x, y, 0xFFFF66CC, true);
            y += 11;
        }
    }

    private static String displayName(Module active, Module hud) {
        return settingBool(hud, "ShowVietnamese", false) ? active.getViName() : active.getName();
    }

    private static void renderTarget(DrawContext context, MinecraftClient mc, Module module) {
        if (!(mc.crosshairTarget instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity target)
                || target == mc.player || !target.isAlive()) return;
        int x = Math.max(4, Math.min(mc.getWindow().getScaledWidth() - 120,
            settingNumber(module, "HudPosX", 120)));
        int y = Math.max(4, Math.min(mc.getWindow().getScaledHeight() - 76,
            settingNumber(module, "HudPosY", 120)));
        String name = target.getName().getString();
        String health = String.format(java.util.Locale.ROOT, "%.1f / %.1f HP", target.getHealth(), target.getMaxHealth());
        String distance = String.format(java.util.Locale.ROOT, "%.1f m", mc.player.distanceTo(target));
        String pops = "";
        if (settingBool(module, "ShowPops", true)) {
            for (Module candidate : ModuleManager.getInstance().getModules()) {
                if (candidate instanceof TotemPopCount counter) {
                    pops = "Pops: " + counter.getPopCount(target.getUuid());
                    break;
                }
            }
        }
        boolean showArmor = settingBool(module, "ShowArmor", true) && target instanceof PlayerEntity;
        int armorWidth = showArmor ? 4 * 18 : 0;
        int width = Math.max(armorWidth, Math.max(mc.textRenderer.getWidth(name),
            Math.max(mc.textRenderer.getWidth(health),
                Math.max(mc.textRenderer.getWidth(distance), mc.textRenderer.getWidth(pops))))) + 14;
        context.fill(x - 5, y - 5, x + width, y + 70, 0xAA101018);
        context.drawText(mc.textRenderer, name, x, y, 0xFFFFFFFF, true);
        if (settingBool(module, "ShowHealthBar", true)) {
            context.drawText(mc.textRenderer, health, x, y + 12, 0xFF55FF55, true);
            int barWidth = Math.max(1, width - 14);
            int barY = y + 25;
            float ratio = target.getMaxHealth() <= 0.0f ? 0.0f
                : Math.max(0.0f, Math.min(1.0f, target.getHealth() / target.getMaxHealth()));
            context.fill(x, barY, x + barWidth, barY + 4, 0xFF552222);
            context.fill(x, barY, x + Math.round(barWidth * ratio), barY + 4, 0xFF55CC66);
        }
        if (settingBool(module, "ShowDistance", true)) context.drawText(mc.textRenderer, distance, x, y + 34, 0xFFCCCCCC, true);
        if (!pops.isEmpty()) context.drawText(mc.textRenderer, pops, x, y + 46, 0xFFFFCC55, true);
        if (showArmor && target instanceof PlayerEntity player) {
            int iconX = x;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = player.getEquippedStack(slot);
                if (!stack.isEmpty()) {
                    context.drawItem(stack, iconX, y + 55);
                }
                iconX += 18;
            }
        }
    }

    private static Module find(ModuleManager manager, String name) {
        for (Module module : manager.getModules()) {
            if (module != null && module.getName().equalsIgnoreCase(name)) return module;
        }
        return null;
    }

    private static String settingMode(Module module, String key, String fallback) {
        Setting setting = module == null ? null : module.getSetting(key);
        return setting == null ? fallback : setting.getMode();
    }

    private static boolean settingBool(Module module, String key, boolean fallback) {
        Setting setting = module == null ? null : module.getSetting(key);
        return setting == null ? fallback : setting.isEnabled();
    }

    private static int settingNumber(Module module, String key, int fallback) {
        Setting setting = module == null ? null : module.getSetting(key);
        return setting == null ? fallback : setting.getValue();
    }
}
