package abyss.client.util;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;

public final class AbyssModuleRuntime {
    private static long nextMineAt;
    private static long nextExpAt;
    private static int replenishTicks;
    private static int autoToolPrevious = -1;
    private static int autoToolSelected = -1;
    private static boolean pressedSneak;
    private static Vec3d lastKnownPosition;
    private static Vec3d deathWaypoint;
    private static boolean recordedDeath;
    private static Object reconnectScreen;
    private static long reconnectAt;

    private AbyssModuleRuntime() {}

    public static Vec3d getDeathWaypoint() { return deathWaypoint; }

    public static void tickDisconnected(MinecraftClient mc) {
        if (mc == null || !(mc.currentScreen instanceof DisconnectedScreen)) {
            reconnectScreen = null;
            reconnectAt = 0L;
            return;
        }
        Module autoReconnect = find(ModuleManager.getInstance(), "AutoReconnect");
        if (autoReconnect == null || !autoReconnect.isEnabled()
                || !settingBool(autoReconnect, "AutoJoin", true)) return;
        ServerInfo server = mc.getCurrentServerEntry();
        if (server == null || server.address == null || server.address.isBlank()) return;
        if (reconnectScreen != mc.currentScreen) {
            reconnectScreen = mc.currentScreen;
            int delay = settingNumber(autoReconnect, "ReconnectDelaySec",
                settingNumber(autoReconnect, "RetrySec", 5));
            reconnectAt = System.currentTimeMillis() + Math.max(1, delay) * 1000L;
            return;
        }
        if (System.currentTimeMillis() < reconnectAt) return;
        reconnectScreen = null;
        ConnectScreen.connect(mc.currentScreen, mc, ServerAddress.parse(server.address), server, false, null);
    }

    private static Module find(ModuleManager manager, String name) {
        if (manager == null) return null;
        for (Module module : manager.getModules()) {
            if (module != null && name.equalsIgnoreCase(module.getName())) return module;
        }
        return null;
    }


    public static void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ModuleManager manager = ModuleManager.getInstance();
        if (mc == null || manager == null || mc.player == null || mc.world == null) return;

        if (mc.player.isAlive()) {
            lastKnownPosition = mc.player.getPos();
            recordedDeath = false;
        } else if (!recordedDeath && lastKnownPosition != null) {
            deathWaypoint = lastKnownPosition;
            recordedDeath = true;
        }

        for (Module module : manager.getModules()) {
            if (module == null || !module.isEnabled()) continue;
            try {
                switch (module.getName()) {
                    case "AutoTool" -> autoTool(mc, module);
                    case "AutoMine" -> autoMine(mc, module);
                    case "AutoLog" -> autoLog(mc, module);
                    case "AutoRespawn" -> autoRespawn(mc, module);
                    case "AutoReplenish" -> autoReplenish(mc, module);
                    case "AutoEXP" -> autoExperience(mc, module);
                    case "Jesus" -> jesus(mc, module);
                    case "SafeWalk" -> safeWalk(mc, module);
                    case "OffhandGap" -> offhandGap(mc, module);
                }
            } catch (Throwable ignored) {
                // An optional utility module must not stop the rest of the client.
            }
        }

        if (pressedSneak && !isEnabled(manager, "SafeWalk")) {
            mc.options.sneakKey.setPressed(false);
            pressedSneak = false;
        }
        if (autoToolPrevious >= 0 && !isEnabled(manager, "AutoTool")) {
            restoreAutoTool(mc);
        }
    }

    private static void autoTool(MinecraftClient mc, Module m) {
        if (!mc.options.attackKey.isPressed() || !(mc.crosshairTarget instanceof BlockHitResult hit)) {
            if (settingBool(m, "SwitchBack", true) && autoToolPrevious >= 0) restoreAutoTool(mc);
            return;
        }
        selectBestTool(mc, mc.world.getBlockState(hit.getBlockPos()));
    }

    private static void autoMine(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.currentScreen != null
                || !(mc.crosshairTarget instanceof BlockHitResult hit)) return;
        BlockPos pos = hit.getBlockPos();
        int range = settingNumber(m, "MineReach", settingNumber(m, "MineRange", 5));
        if (mc.player.getBlockPos().getSquaredDistance(pos) > (double) range * range) return;
        if (settingBool(m, "IgnoreAir", true) && mc.world.getBlockState(pos).isAir()) return;

        long now = System.currentTimeMillis();
        if (now < nextMineAt) return;
        nextMineAt = now + Math.max(0, settingNumber(m, "DelayTicks", 0)) * 50L;
        if (settingBool(m, "AutoSwitch", true)) selectBestTool(mc, mc.world.getBlockState(pos));
        mc.interactionManager.updateBlockBreakingProgress(pos, hit.getSide());
        if (settingBool(m, "Swing", settingBool(m, "SwingArm", true))) mc.player.swingHand(Hand.MAIN_HAND);
    }

    private static void selectBestTool(MinecraftClient mc, net.minecraft.block.BlockState state) {
        float bestSpeed = mc.player.getMainHandStack().getMiningSpeedMultiplier(state);
        int bestSlot = mc.player.getInventory().selectedSlot;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }
        if (bestSlot != mc.player.getInventory().selectedSlot) {
            if (autoToolPrevious < 0) autoToolPrevious = mc.player.getInventory().selectedSlot;
            autoToolSelected = bestSlot;
            mc.player.getInventory().selectedSlot = bestSlot;
        }
    }

    private static void restoreAutoTool(MinecraftClient mc) {
        if (autoToolPrevious >= 0 && mc.player != null) {
            if (mc.player.getInventory().selectedSlot == autoToolSelected) {
                mc.player.getInventory().selectedSlot = autoToolPrevious;
            }
            autoToolPrevious = -1;
            autoToolSelected = -1;
        }
    }

    private static void autoLog(MinecraftClient mc, Module m) {
        if (mc.getNetworkHandler() == null) return;
        int healthThreshold = settingNumber(m, "DisconnectHealth", settingNumber(m, "LogHealth", 6));
        boolean noTotems = settingBool(m, "LogOnNoTotems", true) && !hasTotem(mc);
        boolean lowHealth = mc.player.getHealth() <= healthThreshold;
        if (!lowHealth && !noTotems) return;
        mc.getNetworkHandler().getConnection().disconnect(Text.literal(
            lowHealth ? "Abyss AutoLog: low health" : "Abyss AutoLog: no totem"));
        if (settingBool(m, "AutoDisableAfterLog", true)) m.setEnabled(false);
    }

    private static void autoRespawn(MinecraftClient mc, Module m) {
        if (!mc.player.isDead()) return;
        mc.player.requestRespawn();
    }

    private static void autoReplenish(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        if (replenishTicks > 0) {
            replenishTicks--;
            return;
        }
        int threshold = settingNumber(m, "RefillThreshold", settingNumber(m, "RefillAt", 8));
        for (int hotbar = 0; hotbar < 9; hotbar++) {
            ItemStack current = mc.player.getInventory().getStack(hotbar);
            if (current.isEmpty() || current.getCount() > threshold || !isRefillable(m, current)) continue;
            for (int slot = 9; slot < 36; slot++) {
                ItemStack candidate = mc.player.getInventory().getStack(slot);
                if (!candidate.isEmpty() && ItemStack.areItemsAndComponentsEqual(current, candidate)) {
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                        10 + (slot - 9), hotbar, SlotActionType.SWAP, mc.player);
                    replenishTicks = settingNumber(m, "RefillDelayTicks", 1);
                    return;
                }
            }
        }
    }

    private static boolean isRefillable(Module m, ItemStack stack) {
        if (stack.isOf(Items.END_CRYSTAL)) return settingBool(m, "RefillCrystals", true);
        if (stack.isOf(Items.RESPAWN_ANCHOR)) return settingBool(m, "RefillBlocks", true);
        if (stack.isOf(Items.ENDER_PEARL)) return settingBool(m, "RefillPearls", true);
        if (stack.isOf(Items.TOTEM_OF_UNDYING)) return settingBool(m, "RefillTotems", true);
        return settingBool(m, "RefillBlocks", true) && stack.getItem() instanceof net.minecraft.item.BlockItem;
    }

    private static void autoExperience(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.currentScreen != null) return;
        long now = System.currentTimeMillis();
        if (now < nextExpAt) return;
        int threshold = settingNumber(m, "RepairBelow", settingNumber(m, "MinDurabilityPct", 80));
        boolean needsRepair = false;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getMaxDamage() > 0) {
                int remaining = 100 - stack.getDamage() * 100 / stack.getMaxDamage();
                if (remaining <= threshold) { needsRepair = true; break; }
            }
        }
        if (!needsRepair) return;
        int xpSlot = -1;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.EXPERIENCE_BOTTLE)) { xpSlot = i; break; }
        }
        if (xpSlot < 0) return;
        int previous = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = xpSlot;
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.swingHand(Hand.MAIN_HAND);
        if (settingBool(m, "AutoSwitchBack", true)) mc.player.getInventory().selectedSlot = previous;
        nextExpAt = now + Math.max(1, settingNumber(m, "ThrowDelayTicks", 1)) * 50L;
    }

    private static void jesus(MinecraftClient mc, Module m) {
        if (!mc.player.isTouchingWater() || mc.player.isSneaking() || mc.player.isFallFlying()) return;
        Vec3d velocity = mc.player.getVelocity();
        if (velocity.y < 0.0) {
            double boost = "Bounce".equalsIgnoreCase(settingMode(m, "JesusMode", "Solid")) ? 0.28 : 0.08;
            mc.player.setVelocity(velocity.x, boost, velocity.z);
            mc.player.fallDistance = 0.0f;
        }
    }

    private static void safeWalk(MinecraftClient mc, Module m) {
        boolean enabled = settingBool(m, "EdgeSneak", settingBool(m, "SneakAtEdge", false));
        if (!enabled || !mc.player.isOnGround()) {
            if (pressedSneak) {
                mc.options.sneakKey.setPressed(false);
                pressedSneak = false;
            }
            return;
        }
        boolean moving = mc.player.forwardSpeed != 0.0f || mc.player.sidewaysSpeed != 0.0f;
        boolean edge = moving && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0.0, -0.5, 0.0));
        if (edge && !mc.options.sneakKey.isPressed()) {
            mc.options.sneakKey.setPressed(true);
            pressedSneak = true;
        } else if (!edge && pressedSneak) {
            mc.options.sneakKey.setPressed(false);
            pressedSneak = false;
        }
    }

    private static void offhandGap(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        if (mc.player.getOffHandStack().isOf(Items.GOLDEN_APPLE)
                || mc.player.getOffHandStack().isOf(Items.ENCHANTED_GOLDEN_APPLE)) return;
        if (mc.player.getHealth() > settingNumber(m, "MinHealthToGap", settingNumber(m, "GapHealth", 14))) return;
        if (settingBool(m, "KeepTotem", true) && mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        if (settingBool(m, "StopAtFullAbsorption", true) && mc.player.getAbsorptionAmount() >= 8.0f) return;
        int gapSlot = -1;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) { gapSlot = i; break; }
            if (gapSlot < 0 && stack.isOf(Items.GOLDEN_APPLE)) gapSlot = i;
        }
        if (gapSlot < 0) return;
        if (gapSlot < 9) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 9, gapSlot, SlotActionType.SWAP, mc.player);
        } else {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 10 + (gapSlot - 9),
                mc.player.getInventory().selectedSlot, SlotActionType.SWAP, mc.player);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 9,
                mc.player.getInventory().selectedSlot, SlotActionType.SWAP, mc.player);
        }
    }

    private static boolean hasTotem(MinecraftClient mc) {
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return true;
        for (int i = 0; i < 36; i++) if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return true;
        return false;
    }

    private static boolean isEnabled(ModuleManager manager, String name) {
        for (Module module : manager.getModules()) {
            if (module != null && name.equalsIgnoreCase(module.getName())) return module.isEnabled();
        }
        return false;
    }

    private static boolean settingBool(Module module, String key, boolean fallback) {
        Setting setting = module.getSetting(key);
        return setting == null ? fallback : setting.isEnabled();
    }

    private static int settingNumber(Module module, String key, int fallback) {
        Setting setting = module.getSetting(key);
        return setting == null ? fallback : setting.getValue();
    }

    private static String settingMode(Module module, String key, String fallback) {
        Setting setting = module.getSetting(key);
        return setting == null ? fallback : setting.getMode();
    }
}
