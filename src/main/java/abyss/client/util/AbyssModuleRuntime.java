package abyss.client.util;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;

public final class AbyssModuleRuntime {
    private static long nextClickAt;
    private static long nextTriggerAt;
    private static long nextMineAt;
    private static long nextExpAt;
    private static int respawnTicks;
    private static int replenishTicks;
    private static int autoToolPrevious = -1;
    private static int autoToolSelected = -1;
    private static int autoAxePrevious = -1;
    private static int autoAxeSelected = -1;
    private static int autoSwordPrevious = -1;
    private static int autoSwordSelected = -1;
    private static boolean pressedSneak;
    private static boolean pressedShield;
    private static Vec3d lastKnownPosition;
    private static Vec3d deathWaypoint;
    private static boolean recordedDeath;

    private AbyssModuleRuntime() {}

    public static Vec3d getDeathWaypoint() { return deathWaypoint; }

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
            switch (module.getName()) {
                case "AimAssist" -> aimAssist(mc, module);
                case "AutoBow" -> autoBow(mc, module);
                case "CriticalHits" -> criticalHits(mc, module);
                case "AutoClicker" -> autoClicker(mc, module);
                case "AutoAxe" -> autoAxe(mc, module);
                case "AutoSword" -> autoSword(mc, module);
                case "AutoTool" -> autoTool(mc, module);
                case "AutoMine" -> autoMine(mc, module);
                case "AutoLog" -> autoLog(mc, module);
                case "AutoRespawn" -> autoRespawn(mc, module);
                case "AutoReplenish" -> autoReplenish(mc, module);
                case "AutoEXP" -> autoExperience(mc, module);
                case "AutoShield" -> autoShield(mc, module);
                case "TriggerBot" -> triggerBot(mc, module);
                case "Jesus" -> jesus(mc, module);
                case "SafeWalk" -> safeWalk(mc, module);
                case "OffhandGap" -> offhandGap(mc, module);
                case "AutoTrap" -> autoTrap(mc, module);
                case "Surround" -> surround(mc, module);
                case "HoleFiller" -> holeFiller(mc, module);
            }
        }
        if (pressedSneak && !isEnabled(manager, "SafeWalk")) {
            mc.options.sneakKey.setPressed(false);
            pressedSneak = false;
        }
        if (pressedShield && !isEnabled(manager, "AutoShield")) {
            mc.options.useKey.setPressed(false);
            pressedShield = false;
        }
    }

    private static void aimAssist(MinecraftClient mc, Module m) {
        if (settingBool(m, "RequireWeapon", true) && !isWeapon(mc.player.getMainHandStack())) return;
        if (settingBool(m, "ClickAimOnly", false) && !mc.options.attackKey.isPressed()) return;
        PlayerEntity target = CombatUtils.getBestTarget(6.0, "Distance");
        if (target == null || isBot(mc, target)
                || (settingBool(m, "CheckLineOfSight", true) && !mc.player.canSee(target))) return;
        float[] rotation = RotationUtils.getRotations(target);
        float yawDelta = RotationUtils.wrapDegrees(rotation[0] - mc.player.getYaw());
        float pitchDelta = RotationUtils.wrapDegrees(rotation[1] - mc.player.getPitch());
        float fov = settingNumber(m, "AimFov", 90);
        if (Math.abs(yawDelta) > fov * 0.5f) return;
        float yawStep = Math.max(0.1f, settingNumber(m, "HorizontalAimSpeed", 6) * 0.12f);
        float pitchStep = Math.max(0.1f, settingNumber(m, "VerticalAimSpeed", 4) * 0.12f);
        mc.player.setYaw(mc.player.getYaw() + clamp(yawDelta, -yawStep, yawStep));
        mc.player.setPitch(mc.player.getPitch() + clamp(pitchDelta, -pitchStep, pitchStep));
    }

    private static void autoBow(MinecraftClient mc, Module m) {
        if (!(mc.player.getMainHandStack().getItem() instanceof BowItem)
                || !settingBool(m, "AutoAimBow", false)) return;
        PlayerEntity target = CombatUtils.getBestTarget(32.0, "Distance");
        if (target == null || isBot(mc, target) || !mc.player.canSee(target)) return;
        float[] rotation = RotationUtils.getRotations(target);
        float yawDelta = RotationUtils.wrapDegrees(rotation[0] - mc.player.getYaw());
        float pitchDelta = RotationUtils.wrapDegrees(rotation[1] - mc.player.getPitch());
        mc.player.setYaw(mc.player.getYaw() + clamp(yawDelta, -3.0f, 3.0f));
        mc.player.setPitch(mc.player.getPitch() + clamp(pitchDelta, -2.0f, 2.0f));
    }

    private static void criticalHits(MinecraftClient mc, Module m) {
        if (!mc.options.attackKey.isPressed()
                || !(mc.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || !target.isAlive()) return;
        if (settingBool(m, "WeaponOnly", true) && !isWeapon(mc.player.getMainHandStack())) return;
        if (settingBool(m, "OnlyWithSword", false)
                && !(mc.player.getMainHandStack().getItem() instanceof SwordItem)) return;
        if (settingBool(m, "PauseOnLiquid", true) && (mc.player.isTouchingWater() || mc.player.isInLava())) return;
        if (settingBool(m, "PauseOnLadder", true) && mc.player.isClimbing()) return;
        String mode = settingMode(m, "CritMode", "Jump");
        if ("Packet".equalsIgnoreCase(mode) || !mc.player.isOnGround()) return;
        mc.player.jump();
    }

    private static void autoClicker(MinecraftClient mc, Module m) {
        if (mc.currentScreen != null || mc.player.isUsingItem() && settingBool(m, "PauseWhenEating", true)) return;
        if (settingBool(m, "PauseInInventory", true) && mc.currentScreen != null) return;
        String button = settingMode(m, "ClickButton", "Left");
        boolean leftHeld = mc.options.attackKey.isPressed();
        boolean rightHeld = mc.options.useKey.isPressed();
        if (settingBool(m, "OnlyHold", true) && !leftHeld && !rightHeld) return;
        if (!leftHeld && !rightHeld) return;
        long now = System.currentTimeMillis();
        int minCps = Math.max(1, settingNumber(m, "MinCPS", settingNumber(m, "CPS", 12)));
        int maxCps = Math.max(minCps, settingNumber(m, "MaxCPS", minCps));
        int cps = settingBool(m, "Randomize", true) ? ThreadLocalRandom.current().nextInt(minCps, maxCps + 1) : maxCps;
        long interval = Math.max(1, 1000L / cps);
        if (now < nextClickAt) return;
        nextClickAt = now + interval;
        if ((button.equalsIgnoreCase("Left") || button.equalsIgnoreCase("Both")) && leftHeld) {
            if (mc.interactionManager != null) {
                if (mc.crosshairTarget instanceof EntityHitResult entityHit) {
                    mc.interactionManager.attackEntity(mc.player, entityHit.getEntity());
                    mc.player.swingHand(Hand.MAIN_HAND);
                } else if (mc.crosshairTarget instanceof BlockHitResult blockHit) {
                    mc.interactionManager.updateBlockBreakingProgress(blockHit.getBlockPos(), blockHit.getSide());
                    mc.player.swingHand(Hand.MAIN_HAND);
                }
            }
        }
        if ((button.equalsIgnoreCase("Right") || button.equalsIgnoreCase("Both")) && rightHeld
                && mc.interactionManager != null) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        }
    }

    private static void autoAxe(MinecraftClient mc, Module m) {
        boolean shieldTarget = mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity target && target.isBlocking();
        if (shieldTarget) {
            if (autoAxePrevious < 0) autoAxePrevious = mc.player.getInventory().selectedSlot;
            int axe = findHotbarItem(mc, AxeItem.class);
            if (axe >= 0) {
                autoAxeSelected = axe;
                mc.player.getInventory().selectedSlot = axe;
            }
        } else if (autoAxePrevious >= 0) {
            if (mc.player.getInventory().selectedSlot == autoAxeSelected) {
                mc.player.getInventory().selectedSlot = autoAxePrevious;
            }
            autoAxePrevious = -1;
            autoAxeSelected = -1;
        }
    }

    private static void autoSword(MinecraftClient mc, Module m) {
        boolean attacking = mc.options.attackKey.isPressed()
                && mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target.isAlive();
        if (attacking && !(mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity player && player.isBlocking())) {
            if (autoSwordPrevious < 0) autoSwordPrevious = mc.player.getInventory().selectedSlot;
            int sword = findHotbarItem(mc, SwordItem.class);
            if (sword >= 0) {
                autoSwordSelected = sword;
                mc.player.getInventory().selectedSlot = sword;
            }
        } else if (settingBool(m, "SwitchBackOnIdle", false) && autoSwordPrevious >= 0) {
            if (mc.player.getInventory().selectedSlot == autoSwordSelected) {
                mc.player.getInventory().selectedSlot = autoSwordPrevious;
            }
            autoSwordPrevious = -1;
            autoSwordSelected = -1;
        }
    }

    private static void autoTool(MinecraftClient mc, Module m) {
        if (mc.options.attackKey.isPressed() && mc.crosshairTarget instanceof BlockHitResult hit && mc.interactionManager != null) {
            var state = mc.world.getBlockState(hit.getBlockPos());
            float bestSpeed = 1.0f;
            int bestSlot = -1;
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                float speed = stack.getMiningSpeedMultiplier(state);
                if (speed > bestSpeed) {
                    bestSpeed = speed;
                    bestSlot = i;
                }
            }
            if (bestSlot >= 0 && bestSlot != mc.player.getInventory().selectedSlot) {
                if (autoToolPrevious < 0) autoToolPrevious = mc.player.getInventory().selectedSlot;
                autoToolSelected = bestSlot;
                mc.player.getInventory().selectedSlot = bestSlot;
            }
        } else if (settingBool(m, "SwitchBack", true) && autoToolPrevious >= 0) {
            if (mc.player.getInventory().selectedSlot == autoToolSelected) {
                mc.player.getInventory().selectedSlot = autoToolPrevious;
            }
            autoToolPrevious = -1;
            autoToolSelected = -1;
        }
    }

    private static void autoMine(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.currentScreen != null
                || !(mc.crosshairTarget instanceof BlockHitResult hit)) return;
        BlockPos pos = hit.getBlockPos();
        if (mc.player.getBlockPos().getSquaredDistance(pos) > Math.pow(settingNumber(m, "MineReach", settingNumber(m, "MineRange", 5)), 2)) return;
        if (settingBool(m, "IgnoreAir", true) && mc.world.getBlockState(pos).isAir()) return;
        long now = System.currentTimeMillis();
        if (now < nextMineAt) return;
        nextMineAt = now + Math.max(0, settingNumber(m, "DelayTicks", 0)) * 50L;
        if (settingBool(m, "AutoSwitch", true)) autoTool(mc, m);
        mc.interactionManager.updateBlockBreakingProgress(pos, hit.getSide());
        if (settingBool(m, "Swing", settingBool(m, "SwingArm", true))) mc.player.swingHand(Hand.MAIN_HAND);
    }

    private static void autoLog(MinecraftClient mc, Module m) {
        if (mc.getNetworkHandler() == null) return;
        int healthThreshold = settingNumber(m, "DisconnectHealth", settingNumber(m, "LogHealth", 6));
        boolean noTotems = settingBool(m, "LogOnNoTotems", true) && !hasTotem(mc);
        boolean lowHealth = mc.player.getHealth() <= healthThreshold;
        if (!lowHealth && !noTotems) return;
        mc.getNetworkHandler().getConnection().disconnect(Text.literal(lowHealth ? "Abyss AutoLog: low health" : "Abyss AutoLog: no totem"));
        if (settingBool(m, "AutoDisableAfterLog", true)) m.setEnabled(false);
    }

    private static void autoRespawn(MinecraftClient mc, Module m) {
        if (!mc.player.isDead()) {
            respawnTicks = 0;
            return;
        }
        if (respawnTicks++ < settingNumber(m, "RespawnDelayTicks", settingNumber(m, "RespawnDelay", 2))) return;
        mc.player.requestRespawn();
        respawnTicks = 0;
    }

    private static void autoReplenish(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        if (replenishTicks > 0) {
            replenishTicks--;
            return;
        }
        int selected = mc.player.getInventory().selectedSlot;
        ItemStack current = mc.player.getInventory().getStack(selected);
        int threshold = settingNumber(m, "RefillThreshold", settingNumber(m, "RefillAt", 8));
        if (current.isEmpty() || current.getCount() > threshold) return;
        if (!isRefillable(m, current)) return;
        for (int i = 9; i < 36; i++) {
            ItemStack candidate = mc.player.getInventory().getStack(i);
            if (!candidate.isEmpty() && candidate.getItem() == current.getItem()) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 10 + (i - 9),
                    selected, SlotActionType.SWAP, mc.player);
                replenishTicks = settingNumber(m, "RefillDelayTicks", 1);
                return;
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

    private static void autoShield(MinecraftClient mc, Module m) {
        boolean hasShield = mc.player.getMainHandStack().isOf(Items.SHIELD) || mc.player.getOffHandStack().isOf(Items.SHIELD);
        if (!hasShield || mc.currentScreen != null || mc.player.isUsingItem() && !mc.player.getActiveItem().isOf(Items.SHIELD)) return;
        int range = settingNumber(m, "TriggerRange", 4);
        Entity threat = null;
        for (Entity entity : mc.world.getOtherEntities(mc.player, mc.player.getBoundingBox().expand(range))) {
            if (entity instanceof LivingEntity living && living.isAlive() && living != mc.player) {
                threat = entity;
                break;
            }
        }
        boolean shouldBlock = threat != null && mc.player.getHealth() <= settingNumber(m, "HealthTrigger", 12);
        if (shouldBlock && !mc.options.useKey.isPressed()) {
            mc.options.useKey.setPressed(true);
            pressedShield = true;
        } else if (!shouldBlock && pressedShield) {
            mc.options.useKey.setPressed(false);
            pressedShield = false;
        }
    }

    private static void triggerBot(MinecraftClient mc, Module m) {
        if (mc.currentScreen != null || mc.interactionManager == null
                || !(mc.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || target == mc.player || !target.isAlive()) return;
        if (target instanceof PlayerEntity playerTarget && isBot(mc, playerTarget)) return;
        if (mc.player.distanceTo(target) > settingNumber(m, "HitRange", 4)) return;
        if (settingBool(m, "IgnoreInvisible", true) && target.isInvisible()) return;
        if (settingBool(m, "CheckLineOfSight", true) && !mc.player.canSee(target)) return;
        if (settingBool(m, "RequireWeapon", false) && !isWeapon(mc.player.getMainHandStack())) return;
        if (settingBool(m, "CritOnly", settingBool(m, "OnlyWhenCritting", false))
                && (mc.player.isOnGround() || mc.player.fallDistance <= 0.0f)) return;
        long now = System.currentTimeMillis();
        long delay = settingNumber(m, "ReactionMs", 40) + settingNumber(m, "ExtraDelayMs", 10);
        if (now < nextTriggerAt) return;
        nextTriggerAt = now + delay;
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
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
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 10 + (gapSlot - 9), mc.player.getInventory().selectedSlot, SlotActionType.SWAP, mc.player);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 9, mc.player.getInventory().selectedSlot, SlotActionType.SWAP, mc.player);
        }
    }


    private static void autoTrap(MinecraftClient mc, Module m) {
        PlayerEntity target = CombatUtils.getBestTarget(settingNumber(m, "TargetRange", 5), "Distance");
        if (target == null || isBot(mc, target) || mc.interactionManager == null) return;
        BlockPos base = target.getBlockPos();
        String shape = settingMode(m, "TrapShape", "FullCage");
        int placed = 0;
        int limit = settingNumber(m, "BlocksPerTick", 3);
        for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (placed >= limit) break;
            if (placeBlockAt(mc, base.offset(direction), settingBool(m, "OnlyObsidian", true))) placed++;
        }
        if ("FullCage".equalsIgnoreCase(shape) && placed < limit) {
            for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                if (placed >= limit) break;
                if (placeBlockAt(mc, base.up().offset(direction), settingBool(m, "OnlyObsidian", true))) placed++;
            }
        }
        if ("HeadCover".equalsIgnoreCase(shape) && placed < limit) {
            if (placeBlockAt(mc, base.up(2), settingBool(m, "OnlyObsidian", true))) placed++;
        }
    }

    private static void surround(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || (settingBool(m, "OnlyOnGround", true) && !mc.player.isOnGround())
                || (settingBool(m, "OnlySneak", false) && !mc.player.isSneaking())) return;
        BlockPos base = mc.player.getBlockPos();
        String type = settingMode(m, "BlockType", "Obsidian");
        boolean obsidian = !"Any".equalsIgnoreCase(type) && !"EnderChest".equalsIgnoreCase(type);
        int placed = 0;
        int max = settingNumber(m, "BlocksPerTick", 4);
        for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (placed >= max) break;
            if (placeBlockAt(mc, base.offset(direction), obsidian)) placed++;
        }
    }

    private static void holeFiller(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null) return;
        int range = settingNumber(m, "HorizontalRange", settingNumber(m, "HoleRange", 4));
        int max = settingNumber(m, "MaxPerTick", 2);
        int placed = 0;
        BlockPos center = mc.player.getBlockPos();
        for (int dx = -range; dx <= range && placed < max; dx++) {
            for (int dz = -range; dz <= range && placed < max; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos pos = center.add(dx, 0, dz);
                if (!mc.world.getBlockState(pos).isReplaceable()
                        || !mc.world.getBlockState(pos.up()).isAir()
                        || mc.world.getBlockState(pos.down()).isAir()) continue;
                double distance = mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                if (distance > (double)range * range) continue;
                if (placeBlockAt(mc, pos, settingBool(m, "PreferObsidianHole", true))) placed++;
            }
        }
    }

    private static boolean placeBlockAt(MinecraftClient mc, BlockPos target, boolean obsidianOnly) {
        if (mc.interactionManager == null || !mc.world.getBlockState(target).isReplaceable()) return false;
        if (mc.player.squaredDistanceTo(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5) > 25.0) return false;
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem && (!obsidianOnly
                    || stack.isOf(Items.OBSIDIAN) || stack.isOf(Items.ENDER_CHEST))) {
                slot = i;
                break;
            }
        }
        if (slot < 0) return false;
        int previous = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = slot;
        for (net.minecraft.util.math.Direction face : net.minecraft.util.math.Direction.values()) {
            BlockPos neighbor = target.offset(face.getOpposite());
            var neighborState = mc.world.getBlockState(neighbor);
            if (neighborState.isReplaceable() || neighborState.getCollisionShape(mc.world, neighbor).isEmpty()) continue;
            Vec3d hitPos = Vec3d.ofCenter(neighbor).add(
                face.getOffsetX() * 0.5, face.getOffsetY() * 0.5, face.getOffsetZ() * 0.5);
            BlockHitResult hit = new BlockHitResult(hitPos, face, neighbor, false);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.getInventory().selectedSlot = previous;
            return true;
        }
        mc.player.getInventory().selectedSlot = previous;
        return false;
    }

    private static boolean isBot(MinecraftClient mc, PlayerEntity target) {
        ModuleManager manager = ModuleManager.getInstance();
        Module antiBot = null;
        for (Module candidate : manager.getModules()) {
            if (candidate != null && candidate.getName().equalsIgnoreCase("AntiBot")) { antiBot = candidate; break; }
        }
        if (antiBot == null || !antiBot.isEnabled()) return false;
        if (target.isSpectator() || !target.isAlive()) return true;
        if (settingBool(antiBot, "CheckInvisible", false) && target.isInvisible()) return true;
        if (settingBool(antiBot, "CheckEntityAge", true)
                && target.age < settingNumber(antiBot, "MinAliveTicks", 40)) return true;
        if (settingBool(antiBot, "CheckTabList", true) && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(target.getUuid());
            if (entry == null) return true;
            if (settingBool(antiBot, "IgnoreZeroPing", true)
                    && settingBool(antiBot, "CheckPing", true) && entry.getLatency() <= 0) return true;
        }
        return false;
    }

    private static int findHotbarItem(MinecraftClient mc, Class<?> itemType) {
        for (int i = 0; i < 9; i++) if (itemType.isInstance(mc.player.getInventory().getStack(i).getItem())) return i;
        return -1;
    }

    private static boolean hasTotem(MinecraftClient mc) {
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return true;
        for (int i = 0; i < 36; i++) if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return true;
        return false;
    }

    private static boolean isWeapon(ItemStack stack) {
        return stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem
            || stack.isOf(Items.BOW) || stack.isOf(Items.CROSSBOW) || stack.isOf(Items.TRIDENT);
    }

    private static boolean isEnabled(ModuleManager manager, String name) {
        for (Module module : manager.getModules()) if (module != null && name.equalsIgnoreCase(module.getName())) return module.isEnabled();
        return false;
    }

    private static boolean settingBool(Module m, String name, boolean fallback) {
        Setting setting = m.getSetting(name);
        return setting == null ? fallback : setting.isEnabled();
    }

    private static int settingNumber(Module m, String name, int fallback) {
        Setting setting = m.getSetting(name);
        return setting == null ? fallback : setting.getValue();
    }

    private static String settingMode(Module m, String name, String fallback) {
        Setting setting = m.getSetting(name);
        return setting == null ? fallback : setting.getMode();
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
