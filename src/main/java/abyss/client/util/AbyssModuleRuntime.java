package abyss.client.util;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.module.pack.AntiBot;
import abyss.client.util.CombatUtils;
import abyss.client.util.RotationUtils;
import abyss.client.util.FriendManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.BowItem;
import net.minecraft.util.hit.EntityHitResult;
import java.util.concurrent.ThreadLocalRandom;
import abyss.client.ui.Setting;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.item.ArmorItem;
import java.util.HashSet;
import java.util.Set;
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
    private static int respawnWaitTicks;
    private static boolean respawnNotified;
    private static Object reconnectScreen;
    private static long reconnectAt;
    private static long nextGhostHandAt;
    private static int inventoryCleanDelay;
    private static int dupeScanDelay;
    private static int surroundDelay;
    private static int selfTrapDelay;
    private static int holeFillerDelay;
    private static final Set<String> dupeWarnings = new HashSet<>();
    private static boolean pressedShield;
    private static int autoWeaponPrevious = -1;
    private static int autoWeaponSelected = -1;
    private static int bowSpamTicks;
    private static long nextBowSpamAt;
    private static long nextAutoClickAt;
    private static long nextTriggerAt;
    private static int autoClickBurstCount;
    private static int autoClickPauseTicks;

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
                    case "AimAssist" -> aimAssist(mc, module);
                    case "AutoShield" -> autoShield(mc, module);
                    case "AutoSword" -> autoSword(mc, module);
                    case "AutoAxe" -> autoAxe(mc, module);
                    case "AutoBow" -> autoBow(mc, module);
                    case "FastBow" -> fastBow(mc, module);
                    case "BowSpam" -> bowSpam(mc, module);
                    case "AutoClicker" -> autoClicker(mc, module);
                    case "CriticalHits" -> criticalHits(mc, module);
                    case "TriggerBot" -> triggerBot(mc, module);
                    case "Burrow" -> burrow(mc, module);
                    case "AutoTrap" -> autoTrap(mc, module);
                    case "AutoLog" -> autoLog(mc, module);
                    case "AutoRespawn" -> autoRespawn(mc, module);
                    case "AutoReplenish" -> autoReplenish(mc, module);
                    case "AutoEXP" -> autoExperience(mc, module);
                    case "Jesus" -> jesus(mc, module);
                    case "SafeWalk" -> safeWalk(mc, module);
                    case "OffhandGap" -> offhandGap(mc, module);
                    case "GhostHand" -> ghostHand(mc, module);
                    case "InventoryCleaner" -> inventoryCleaner(mc, module);
                    case "DupeCheck" -> dupeCheck(mc, module);
                    case "Surround" -> surround(mc, module);
                    case "SelfTrap" -> selfTrap(mc, module);
                    case "HoleFiller" -> holeFiller(mc, module);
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
        if (autoWeaponPrevious >= 0 && !isEnabled(manager, "AutoSword") && !isEnabled(manager, "AutoAxe")) {
            restoreAutoWeapon(mc);
        }
        if (pressedShield && !isEnabled(manager, "AutoShield")) {
            mc.options.useKey.setPressed(false);
            pressedShield = false;
        }
        if (!isEnabled(manager, "BowSpam") && mc.options != null) {
            mc.options.useKey.setPressed(false);
            bowSpamTicks = 0;
        }
    }

    private static void ghostHand(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.currentScreen != null || !mc.options.useKey.isPressed()) return;
        long now = System.currentTimeMillis();
        if (now < nextGhostHandAt) return;
        double range = Math.min(7.0, Math.max(
            settingNumber(m, "ReachBlock", 4), settingNumber(m, "InteractReach", 5)));
        if (range <= 4.5) return;
        var hitResult = mc.player.raycast(range, 1.0f, false);
        if (!(hitResult instanceof BlockHitResult hit)) return;
        double distance = mc.player.getEyePos().squaredDistanceTo(hit.getPos());
        if (distance <= 4.5 * 4.5) return;
        var state = mc.world.getBlockState(hit.getBlockPos());
        if (settingBool(m, "ContainersOnly", true)
                && !(state.getBlock() instanceof BlockWithEntity)) return;
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        mc.player.swingHand(Hand.MAIN_HAND);
        nextGhostHandAt = now + 250L;
    }

    private static void inventoryCleaner(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        if (settingBool(m, "OnlyInInventoryGui", true) && !(mc.currentScreen instanceof InventoryScreen)) return;
        if (inventoryCleanDelay > 0) {
            inventoryCleanDelay--;
            return;
        }
        for (int slot = 9; slot < 36; slot++) {
            ItemStack stack = mc.player.getInventory().getStack(slot);
            if (stack.isEmpty()) continue;
            boolean junk = settingBool(m, "DropJunk", false) && isKnownJunk(stack, m);
            boolean duplicateArmor = settingBool(m, "DropDupedArmor", false)
                && stack.getItem() instanceof ArmorItem
                && isSameAsEquipped(mc, stack);
            boolean weakerTool = settingBool(m, "DropWeakerTools", false)
                && isWeakerToolThanAnother(mc, slot, stack);
            if (!junk && !duplicateArmor && !weakerTool) continue;
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                slot, 1, SlotActionType.THROW, mc.player);
            inventoryCleanDelay = Math.max(0, settingNumber(m, "CleanDelayTicks", 2));
            return;
        }
    }

    private static boolean isKnownJunk(ItemStack stack, Module module) {
        if (settingBool(module, "KeepFood", true)
                && stack.contains(net.minecraft.component.DataComponentTypes.FOOD)) return false;
        if (settingBool(module, "KeepTools", true)
                && (stack.getItem() instanceof net.minecraft.item.ToolItem
                    || stack.getItem() instanceof net.minecraft.item.ArmorItem)) return false;
        if (settingBool(module, "KeepBlocks", true)
                && stack.getItem() instanceof net.minecraft.item.BlockItem) return false;
        return stack.isOf(Items.ROTTEN_FLESH)
            || stack.isOf(Items.POISONOUS_POTATO)
            || stack.isOf(Items.SPIDER_EYE);
    }

    private static boolean isWeakerToolThanAnother(MinecraftClient mc, int sourceSlot, ItemStack source) {
        net.minecraft.block.BlockState sample;
        int category;
        if (source.getItem() instanceof net.minecraft.item.PickaxeItem) {
            category = 1;
            sample = net.minecraft.block.Blocks.STONE.getDefaultState();
        } else if (source.getItem() instanceof AxeItem) {
            category = 2;
            sample = net.minecraft.block.Blocks.OAK_LOG.getDefaultState();
        } else if (source.getItem() instanceof net.minecraft.item.ShovelItem) {
            category = 3;
            sample = net.minecraft.block.Blocks.DIRT.getDefaultState();
        } else if (source.getItem() instanceof net.minecraft.item.HoeItem) {
            category = 4;
            sample = net.minecraft.block.Blocks.OAK_LEAVES.getDefaultState();
        } else {
            return false;
        }
        float sourceSpeed = source.getMiningSpeedMultiplier(sample);
        for (int slot = 0; slot < 36; slot++) {
            if (slot == sourceSlot) continue;
            ItemStack candidate = mc.player.getInventory().getStack(slot);
            if (candidate.isEmpty()) continue;
            boolean sameCategory = switch (category) {
                case 1 -> candidate.getItem() instanceof net.minecraft.item.PickaxeItem;
                case 2 -> candidate.getItem() instanceof AxeItem;
                case 3 -> candidate.getItem() instanceof net.minecraft.item.ShovelItem;
                case 4 -> candidate.getItem() instanceof net.minecraft.item.HoeItem;
                default -> false;
            };
            if (!sameCategory) continue;
            float candidateSpeed = candidate.getMiningSpeedMultiplier(sample);
            if (candidateSpeed > sourceSpeed + 0.01f) return true;
            if (Math.abs(candidateSpeed - sourceSpeed) <= 0.01f
                    && source.getMaxDamage() > 0 && candidate.getMaxDamage() > 0
                    && candidate.getDamage() < source.getDamage()) return true;
        }
        return false;
    }

    private static boolean isSameAsEquipped(MinecraftClient mc, ItemStack stack) {
        for (net.minecraft.entity.EquipmentSlot slot : new net.minecraft.entity.EquipmentSlot[]{
                net.minecraft.entity.EquipmentSlot.HEAD, net.minecraft.entity.EquipmentSlot.CHEST,
                net.minecraft.entity.EquipmentSlot.LEGS, net.minecraft.entity.EquipmentSlot.FEET}) {
            ItemStack equipped = mc.player.getEquippedStack(slot);
            if (!equipped.isEmpty() && ItemStack.areItemsAndComponentsEqual(stack, equipped)) return true;
        }
        return false;
    }

    private static void dupeCheck(MinecraftClient mc, Module m) {
        if (!settingBool(m, "ScanInventory", true) || dupeScanDelay-- > 0) return;
        dupeScanDelay = 40;
        for (int i = 0; i < 36; i++) {
            ItemStack candidate = mc.player.getInventory().getStack(i);
            if (candidate.isEmpty() || candidate.getMaxCount() > 1) continue;
            int count = 0;
            for (int j = 0; j < 36; j++) {
                ItemStack other = mc.player.getInventory().getStack(j);
                if (!other.isEmpty() && ItemStack.areItemsAndComponentsEqual(candidate, other)) count++;
            }
            if (count > 1) {
                String key = candidate.getItem().toString() + ":" + candidate.getName().getString();
                if (dupeWarnings.add(key) && settingBool(m, "WarnDuplicate", true)
                        && settingBool(m, "ChatAlert", true) && mc.inGameHud != null) {
                    mc.inGameHud.getChatHud().addMessage(Text.literal(
                        "DupeCheck: " + count + " identical " + candidate.getName().getString() + " items found."));
                }
                return;
            }
        }
        dupeWarnings.clear();
    }


    private static void surround(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.currentScreen != null) return;
        if (settingBool(m, "OnlyOnGround", true) && !mc.player.isOnGround()) return;
        if (settingBool(m, "OnlyWhenStanding", true)
                && (mc.player.forwardSpeed != 0.0f || mc.player.sidewaysSpeed != 0.0f)) return;
        if (settingBool(m, "OnlySneak", false) && !mc.player.isSneaking()) return;
        if (surroundDelay > 0) { surroundDelay--; return; }
        BlockPos base = mc.player.getBlockPos();
        int max = Math.max(1, Math.min(8, settingNumber(m, "BlocksPerTick", settingNumber(m, "MaxSurroundBlocks", 4))));
        boolean obsidianOnly = !"Any".equalsIgnoreCase(settingMode(m, "BlockType", "Obsidian"));
        int placed = 0;
        for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (placed >= max) break;
            if (placeBlockAt(mc, base.offset(direction), obsidianOnly, settingBool(m, "Swing", true))) placed++;
        }
        if (settingBool(m, "ProtectHead", false) && placed < max) {
            if (placeBlockAt(mc, base.up(2), obsidianOnly, settingBool(m, "Swing", true))) placed++;
        }
        if (placed > 0) surroundDelay = Math.max(settingNumber(m, "TickDelay", 0),
            Math.max(settingNumber(m, "StepDelay", 0), settingNumber(m, "SurroundDelayTicks", 0)));
    }

    private static void selfTrap(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.currentScreen != null) return;
        if (settingBool(m, "OnlySafe", true) && !mc.player.isOnGround()) return;
        if (selfTrapDelay > 0) { selfTrapDelay--; return; }
        BlockPos base = mc.player.getBlockPos();
        String mode = settingMode(m, "TrapMode", "FullBox");
        boolean obsidianOnly = settingBool(m, "OnlyObsidian", true);
        int max = Math.max(1, Math.min(8, settingNumber(m, "BlocksPerTick", 3)));
        int placed = 0;
        if ("HeadOnly".equalsIgnoreCase(mode)) {
            if (placeBlockAt(mc, base.up(2), obsidianOnly, true)) placed++;
        } else {
            for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                if (placed >= max) break;
                if (placeBlockAt(mc, base.offset(direction), obsidianOnly, true)) placed++;
            }
            if ("FullBox".equalsIgnoreCase(mode) && settingBool(m, "HeadCover", true) && placed < max) {
                if (placeBlockAt(mc, base.up(2), obsidianOnly, true)) placed++;
            } else if ("AntiStep".equalsIgnoreCase(mode) && placed < max) {
                for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                    if (placed >= max) break;
                    if (placeBlockAt(mc, base.up().offset(direction), obsidianOnly, true)) placed++;
                }
            }
        }
        if (placed > 0) selfTrapDelay = Math.max(0, settingNumber(m, "StepDelay", 0));
    }

    private static void holeFiller(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.currentScreen != null) return;
        if (holeFillerDelay > 0) { holeFillerDelay--; return; }
        int range = Math.max(1, Math.min(7, settingNumber(m, "HorizontalRange", settingNumber(m, "HoleRange", 4))));
        int vertical = Math.max(1, Math.min(6, settingNumber(m, "VerticalRange", 3)));
        int max = Math.max(1, Math.min(8, settingNumber(m, "MaxPerTick", settingNumber(m, "MaxHolesTick", 2))));
        BlockPos center = mc.player.getBlockPos();
        int placed = 0;
        for (int dy = -vertical; dy <= vertical && placed < max; dy++) {
            for (int dx = -range; dx <= range && placed < max; dx++) {
                for (int dz = -range; dz <= range && placed < max; dz++) {
                    BlockPos pos = center.add(dx, dy, dz);
                    if (!mc.world.getBlockState(pos).isReplaceable()
                            || !mc.world.getBlockState(pos.up()).isAir()
                            || mc.world.getBlockState(pos.down()).isReplaceable()) continue;
                    if (mc.player.getBoundingBox().intersects(
                            pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0)) continue;
                    boolean enclosed = true;
                    for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                        if (mc.world.getBlockState(pos.offset(direction)).isReplaceable()) {
                            enclosed = false;
                            break;
                        }
                    }
                    if (!enclosed) continue;
                    double distSq = mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (distSq > (double)range * range + (double)vertical * vertical) continue;
                    if (placeBlockAt(mc, pos, settingBool(m, "PreferObsidianHole", true),
                            settingBool(m, "Swing", true))) placed++;
                }
            }
        }
        if (placed > 0) holeFillerDelay = Math.max(
            settingNumber(m, "PlaceDelay", 0), settingNumber(m, "FillDelayTicks", 0));
    }

    private static boolean placeBlockAt(MinecraftClient mc, BlockPos target, boolean obsidianOnly, boolean swing) {
        return placeBlockAt(mc, target, obsidianOnly, swing, null);
    }

    private static boolean placeBlockAt(MinecraftClient mc, BlockPos target, boolean obsidianOnly, boolean swing,
                                        net.minecraft.item.Item preferredItem) {
        if (mc.interactionManager == null || !mc.world.getBlockState(target).isReplaceable()) return false;
        if (mc.player.squaredDistanceTo(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5) > 36.0) return false;
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof net.minecraft.item.BlockItem
                    && (preferredItem == null
                        ? (!obsidianOnly || stack.isOf(Items.OBSIDIAN) || stack.isOf(Items.ENDER_CHEST))
                        : stack.isOf(preferredItem))) {
                slot = i;
                break;
            }
        }
        if (slot < 0) return false;
        int previous = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = slot;
        for (net.minecraft.util.math.Direction face : net.minecraft.util.math.Direction.values()) {
            BlockPos neighbor = target.offset(face.getOpposite());
            var state = mc.world.getBlockState(neighbor);
            if (state.isReplaceable() || state.getCollisionShape(mc.world, neighbor).isEmpty()) continue;
            Vec3d hitPos = Vec3d.ofCenter(neighbor).add(
                face.getOffsetX() * 0.5, face.getOffsetY() * 0.5, face.getOffsetZ() * 0.5);
            BlockHitResult hit = new BlockHitResult(hitPos, face, neighbor, false);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            if (swing) mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.getInventory().selectedSlot = previous;
            return true;
        }
        mc.player.getInventory().selectedSlot = previous;
        return false;
    }

    private static void autoTool(MinecraftClient mc, Module m) {
        if (!mc.options.attackKey.isPressed() || !(mc.crosshairTarget instanceof BlockHitResult hit)) {
            if ((settingBool(m, "SwitchBack", true) || settingBool(m, "SwitchBackAfterBreak", true))
                    && autoToolPrevious >= 0) restoreAutoTool(mc);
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
            Module autoToolModule = find(ModuleManager.getInstance(), "AutoTool");
            if (autoToolModule != null && settingBool(autoToolModule, "AntiBreakSave", true)
                    && stack.getMaxDamage() > 0) {
                int remaining = stack.getMaxDamage() - stack.getDamage();
                if (remaining <= settingNumber(autoToolModule, "SaveDurability", 10)) speed = 0.0f;
            }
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
        int healthThreshold = settingNumber(m, "DisconnectHealth",
            settingNumber(m, "LogHealth", 6));
        boolean noTotems = (settingBool(m, "LogOnNoTotems", true)
            || settingBool(m, "OnLowTotem", false)) && !hasTotem(mc);
        boolean lowHealth = mc.player.getHealth() <= healthThreshold;
        boolean enemyNear = false;
        if (settingBool(m, "LogOnEnemyNear", false)) {
            double radius = Math.max(4, settingNumber(m, "EnemyRadius", 16));
            for (PlayerEntity other : mc.world.getPlayers()) {
                if (other == mc.player || !other.isAlive() || other.isSpectator()
                        || AntiBot.isBot(mc, other) || FriendManager.isFriend(other)) continue;
                if (mc.player.getScoreboardTeam() != null
                        && mc.player.getScoreboardTeam() == other.getScoreboardTeam()) continue;
                if (mc.player.squaredDistanceTo(other) <= radius * radius) {
                    enemyNear = true;
                    break;
                }
            }
        }
        if (!lowHealth && !noTotems && !enemyNear) return;
        String reason = lowHealth ? "low health" : noTotems ? "no totem" : "enemy nearby";
        mc.getNetworkHandler().getConnection().disconnect(Text.literal("Abyss AutoLog: " + reason));
        if (settingBool(m, "AutoDisableAfterLog", true)) m.setEnabled(false);
    }

    private static void autoRespawn(MinecraftClient mc, Module m) {
        if (!mc.player.isDead()) {
            respawnWaitTicks = 0;
            respawnNotified = false;
            return;
        }
        if (!respawnNotified && settingBool(m, "LogDeathCoords", true)
                && mc.inGameHud != null && lastKnownPosition != null) {
            String location = String.format(Locale.ROOT, "Death location: %.1f %.1f %.1f",
                lastKnownPosition.x, lastKnownPosition.y, lastKnownPosition.z);
            mc.inGameHud.getChatHud().addMessage(Text.literal(location));
            respawnNotified = true;
        }
        int legacyDelay = settingNumber(m, "RespawnDelay", 2);
        int configuredDelay = settingNumber(m, "RespawnDelayTicks", 5);
        int delay = Math.max(0, legacyDelay != 2 ? legacyDelay : configuredDelay);
        if (respawnWaitTicks++ < delay) return;
        mc.player.requestRespawn();
        respawnWaitTicks = 0;
    }

    private static void autoReplenish(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        if (replenishTicks > 0) {
            replenishTicks--;
            return;
        }
        int legacyThreshold = settingNumber(m, "RefillAt", 8);
        int configuredThreshold = settingNumber(m, "RefillThreshold", 16);
        int threshold = legacyThreshold != 8 ? legacyThreshold : configuredThreshold;
        int startHotbar = settingBool(m, "HotbarOnly", false) ? mc.player.getInventory().selectedSlot : 0;
        int endHotbar = settingBool(m, "HotbarOnly", false) ? startHotbar + 1 : 9;
        for (int hotbar = startHotbar; hotbar < endHotbar; hotbar++) {
            ItemStack current = mc.player.getInventory().getStack(hotbar);
            if (current.isEmpty() || current.getCount() > threshold || !isRefillable(m, current)) continue;
            for (int slot = 9; slot < 36; slot++) {
                ItemStack candidate = mc.player.getInventory().getStack(slot);
                if (!candidate.isEmpty() && ItemStack.areItemsAndComponentsEqual(current, candidate)) {
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                        slot, hotbar, SlotActionType.SWAP, mc.player);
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
        if (settingBool(m, "StopWhenFull", true) && mc.player.experienceProgress >= 0.999f) return;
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
        float previousPitch = mc.player.getPitch();
        mc.player.getInventory().selectedSlot = xpSlot;
        if (settingBool(m, "LookDownFeet", true)) mc.player.setPitch(90.0f);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.swingHand(Hand.MAIN_HAND);
        mc.player.setPitch(previousPitch);
        if (settingBool(m, "RestoreSlot", settingBool(m, "AutoSwitchBack", true))) {
            mc.player.getInventory().selectedSlot = previous;
        }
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
        if (settingBool(m, "RequireSwordInHand", true)
                && !(mc.player.getMainHandStack().getItem() instanceof SwordItem)) return;
        if (mc.player.getOffHandStack().isOf(Items.GOLDEN_APPLE)
                || mc.player.getOffHandStack().isOf(Items.ENCHANTED_GOLDEN_APPLE)) return;
        if (mc.player.getHealth() > settingNumber(m, "MinHealthToGap", settingNumber(m, "GapHealth", 14))) return;
        if (settingBool(m, "KeepTotem", true) && mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        if (settingBool(m, "StopAtFullAbsorption", true) && mc.player.getAbsorptionAmount() >= 8.0f) return;
        int gapSlot = -1;
        boolean preferEnchanted = settingBool(m, "PreferEnchantedGap", true);
        for (int pass = 0; pass < 2 && gapSlot < 0; pass++) {
            boolean seekEnchanted = pass == 0 ? preferEnchanted : !preferEnchanted;
            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (seekEnchanted && stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) { gapSlot = i; break; }
                if (!seekEnchanted && stack.isOf(Items.GOLDEN_APPLE)) { gapSlot = i; break; }
            }
        }
        if (gapSlot < 0) return;
        if (gapSlot < 9) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45, gapSlot, SlotActionType.SWAP, mc.player);
        } else {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, gapSlot,
                mc.player.getInventory().selectedSlot, SlotActionType.SWAP, mc.player);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45,
                mc.player.getInventory().selectedSlot, SlotActionType.SWAP, mc.player);
        }
    }


    private static PlayerEntity getCombatTarget(MinecraftClient mc, double range, boolean requireSight) {
        PlayerEntity target = CombatUtils.getBestTarget(range, "Distance");
        if (target == null || AntiBot.isBot(mc, target)) return null;
        if (requireSight && !mc.player.canSee(target)) return null;
        return target;
    }

    private static boolean isWeapon(ItemStack stack) {
        return stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem
            || stack.getItem() instanceof BowItem || stack.isOf(Items.CROSSBOW)
            || stack.isOf(Items.TRIDENT);
    }

    private static void aimAssist(MinecraftClient mc, Module m) {
        if (settingBool(m, "RequireWeapon", true) && !isWeapon(mc.player.getMainHandStack())) return;
        if (settingBool(m, "ClickAimOnly", false) && !mc.options.attackKey.isPressed()) return;
        PlayerEntity target = getCombatTarget(mc, 6.0, settingBool(m, "CheckLineOfSight", true));
        if (target == null) return;

        String part = settingMode(m, "AimPart", "Chest");
        double targetY = switch (part) {
            case "Head" -> target.getY() + target.getHeight() * 0.90;
            case "Eyes" -> target.getY() + target.getEyeHeight(target.getPose());
            case "Closest" -> target.getY() + target.getHeight() * 0.65;
            default -> target.getY() + target.getHeight() * 0.55;
        };
        Vec3d diff = new Vec3d(target.getX(), targetY, target.getZ()).subtract(mc.player.getEyePos());
        double horizontal = Math.hypot(diff.x, diff.z);
        float wantedYaw = (float)Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0f;
        float wantedPitch = (float)-Math.toDegrees(Math.atan2(diff.y, horizontal));
        float yawDelta = RotationUtils.wrapDegrees(wantedYaw - mc.player.getYaw());
        float pitchDelta = RotationUtils.wrapDegrees(wantedPitch - mc.player.getPitch());
        float fov = settingNumber(m, "AimFov", 90);
        if (Math.abs(yawDelta) > fov * 0.5f) return;
        float yawStep = Math.max(0.1f, settingNumber(m, "HorizontalAimSpeed",
            settingNumber(m, "YawSpeed", 6)) * 0.12f);
        float pitchStep = Math.max(0.1f, settingNumber(m, "VerticalAimSpeed",
            settingNumber(m, "PitchSpeed", 4)) * 0.12f);
        mc.player.setYaw(mc.player.getYaw() + clamp(yawDelta, -yawStep, yawStep));
        mc.player.setPitch(mc.player.getPitch() + clamp(pitchDelta, -pitchStep, pitchStep));
    }

    private static void autoShield(MinecraftClient mc, Module m) {
        boolean hasShield = mc.player.getMainHandStack().isOf(Items.SHIELD)
            || mc.player.getOffHandStack().isOf(Items.SHIELD);
        boolean threat = false;
        if (hasShield && mc.currentScreen == null && !mc.player.isUsingItem()) {
            double range = Math.max(2, settingNumber(m, "TriggerRange", 4));
            for (Entity entity : mc.world.getOtherEntities(mc.player, mc.player.getBoundingBox().expand(range))) {
                if (!entity.isAlive()) continue;
                double distanceSq = mc.player.squaredDistanceTo(entity);
                if (distanceSq > range * range) continue;
                if (settingBool(m, "BlockArrows", true) && entity instanceof ProjectileEntity) {
                    threat = true;
                    break;
                }
                if (settingBool(m, "BlockExplosions", true)
                        && (entity instanceof EndCrystalEntity || entity instanceof CreeperEntity)) {
                    threat = true;
                    break;
                }
                if (settingBool(m, "BlockMelee", true)
                        && (entity instanceof HostileEntity || entity instanceof PlayerEntity)) {
                    threat = true;
                    break;
                }
            }
        }
        boolean shouldBlock = hasShield && threat
            && mc.player.getHealth() <= settingNumber(m, "HealthTrigger", 12);
        if (shouldBlock) {
            mc.options.useKey.setPressed(true);
            pressedShield = true;
        } else if (pressedShield) {
            mc.options.useKey.setPressed(false);
            pressedShield = false;
        }
    }

    private static void autoSword(MinecraftClient mc, Module m) {
        boolean attacking = mc.options.attackKey.isPressed()
            && mc.crosshairTarget instanceof EntityHitResult hit
            && hit.getEntity() instanceof LivingEntity target && target.isAlive()
            && ( !(target instanceof PlayerEntity) || !settingBool(m, "PlayersOnly", true)
                || target instanceof PlayerEntity);
        if (attacking && mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity playerTarget
                && AntiBot.isBot(mc, playerTarget)) attacking = false;
        if (attacking) {
            int slot = findBestSwordSlot(mc);
            if (slot >= 0 && slot != mc.player.getInventory().selectedSlot) {
                rememberAutoWeaponSlot(mc);
                autoWeaponSelected = slot;
                mc.player.getInventory().selectedSlot = slot;
            }
        } else if ((settingBool(m, "ReturnSlot", true) || settingBool(m, "SwitchBackOnIdle", false))
                && autoWeaponPrevious >= 0) {
            restoreAutoWeapon(mc);
        }
    }

    private static int findBestSwordSlot(MinecraftClient mc) {
        int bestSlot = -1;
        int bestTier = -1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.player.getInventory().getStack(slot);
            int tier = stack.isOf(Items.NETHERITE_SWORD) ? 6
                : stack.isOf(Items.DIAMOND_SWORD) ? 5
                : stack.isOf(Items.IRON_SWORD) ? 4
                : stack.isOf(Items.GOLDEN_SWORD) ? 3
                : stack.isOf(Items.STONE_SWORD) ? 2
                : stack.isOf(Items.WOODEN_SWORD) ? 1 : -1;
            if (tier > bestTier) { bestTier = tier; bestSlot = slot; }
        }
        return bestSlot;
    }

    private static void autoAxe(MinecraftClient mc, Module m) {
        PlayerEntity target = mc.crosshairTarget instanceof EntityHitResult hit
            && hit.getEntity() instanceof PlayerEntity playerTarget ? playerTarget : null;
        boolean onlyWhenShielding = settingBool(m, "OnlyWhenShielding", true);
        boolean shouldSwitch = target != null && (!onlyWhenShielding || target.isBlocking())
            && settingBool(m, "BreakShield", true);
        if (!shouldSwitch) {
            if (autoWeaponPrevious >= 0 && settingBool(m, "ReturnSlot", true)
                    && settingBool(m, "SwitchBackAfterHit", true)) restoreAutoWeapon(mc);
            return;
        }
        int slot = findBestAxeSlot(mc, settingBool(m, "PreferEfficiency", true));
        if (slot >= 0 && slot != mc.player.getInventory().selectedSlot) {
            rememberAutoWeaponSlot(mc);
            autoWeaponSelected = slot;
            mc.player.getInventory().selectedSlot = slot;
        }
    }

    private static int findBestAxeSlot(MinecraftClient mc, boolean preferEfficiency) {
        int bestSlot = -1;
        double bestScore = -1.0;
        var sample = net.minecraft.block.Blocks.OAK_LOG.getDefaultState();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.player.getInventory().getStack(slot);
            int tier = stack.isOf(Items.NETHERITE_AXE) ? 6
                : stack.isOf(Items.DIAMOND_AXE) ? 5
                : stack.isOf(Items.IRON_AXE) ? 4
                : stack.isOf(Items.GOLDEN_AXE) ? 3
                : stack.isOf(Items.STONE_AXE) ? 2
                : stack.isOf(Items.WOODEN_AXE) ? 1 : -1;
            if (tier < 0) continue;
            double score = tier * 100.0;
            if (preferEfficiency) score += stack.getMiningSpeedMultiplier(sample);
            if (score > bestScore) { bestScore = score; bestSlot = slot; }
        }
        return bestSlot;
    }

    private static void rememberAutoWeaponSlot(MinecraftClient mc) {
        if (autoWeaponPrevious < 0) autoWeaponPrevious = mc.player.getInventory().selectedSlot;
    }

    private static void restoreAutoWeapon(MinecraftClient mc) {
        if (autoWeaponPrevious >= 0 && mc.player != null) {
            if (mc.player.getInventory().selectedSlot == autoWeaponSelected) {
                mc.player.getInventory().selectedSlot = autoWeaponPrevious;
            }
            autoWeaponPrevious = -1;
            autoWeaponSelected = -1;
        }
    }

    private static void autoBow(MinecraftClient mc, Module m) {
        if (!(mc.player.getMainHandStack().getItem() instanceof BowItem)) return;

        if (settingBool(m, "AutoAimBow", settingBool(m, "AimTarget", true))) {
            PlayerEntity target = getCombatTarget(mc, 32.0, true);
            if (target != null) {
                Vec3d targetPos = target.getPos().add(0, target.getHeight() * 0.75, 0);
                if (settingBool(m, "PredictTarget", true)) {
                    targetPos = targetPos.add(target.getVelocity().multiply(0.75));
                }
                Vec3d diff = targetPos.subtract(mc.player.getEyePos());
                double horizontal = Math.hypot(diff.x, diff.z);
                float yaw = (float)Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0f;
                float pitch = (float)-Math.toDegrees(Math.atan2(diff.y, horizontal));
                mc.player.setYaw(mc.player.getYaw() + clamp(RotationUtils.wrapDegrees(yaw - mc.player.getYaw()), -3.0f, 3.0f));
                mc.player.setPitch(mc.player.getPitch() + clamp(RotationUtils.wrapDegrees(pitch - mc.player.getPitch()), -2.0f, 2.0f));
            }
        }

        if (mc.interactionManager != null && mc.player.isUsingItem()
                && mc.player.getActiveItem().getItem() instanceof BowItem) {
            int legacyTicks = settingNumber(m, "PullTicks", 20);
            int configuredTicks = settingNumber(m, "ChargeTicks", 20);
            int required = Math.max(4, Math.min(25, configuredTicks != 20 ? configuredTicks : legacyTicks));
            if (mc.player.getItemUseTime() >= required) {
                mc.interactionManager.stopUsingItem(mc.player);
                mc.options.useKey.setPressed(false);
            }
        }
    }

    private static void fastBow(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.currentScreen != null
                || !mc.player.isUsingItem()
                || !(mc.player.getActiveItem().getItem() instanceof BowItem)) return;
        if (settingBool(m, "OnlyOnGround", true) && !mc.player.isOnGround()) return;
        int boost = Math.max(1, Math.min(5, settingNumber(m, "ChargeBoost", 2)));
        int requiredTicks = Math.max(4, 20 / boost);
        if (mc.player.getItemUseTime() < requiredTicks) return;
        mc.interactionManager.stopUsingItem(mc.player);
        if (mc.options != null) mc.options.useKey.setPressed(false);
    }

    private static void bowSpam(MinecraftClient mc, Module m) {
        if (mc.currentScreen != null || mc.interactionManager == null) return;
        if (settingBool(m, "OnlyWhenMoving", false)
                && mc.player.forwardSpeed == 0.0f && mc.player.sidewaysSpeed == 0.0f) return;
        if (settingBool(m, "RequireTarget", false) && getCombatTarget(mc, 32.0, true) == null) return;
        if (!(mc.player.getMainHandStack().getItem() instanceof BowItem)) {
            if (settingBool(m, "AutoSwitch", false)) {
                int bowSlot = -1;
                for (int i = 0; i < 9; i++) {
                    if (mc.player.getInventory().getStack(i).getItem() instanceof BowItem) { bowSlot = i; break; }
                }
                if (bowSlot >= 0) mc.player.getInventory().selectedSlot = bowSlot;
            }
            if (!(mc.player.getMainHandStack().getItem() instanceof BowItem)) return;
        }
        long now = System.currentTimeMillis();
        if (now < nextBowSpamAt) return;
        if (!mc.player.isUsingItem()) {
            mc.options.useKey.setPressed(true);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            bowSpamTicks = 0;
        } else if (mc.player.getActiveItem().getItem() instanceof BowItem) {
            bowSpamTicks++;
            int release = Math.max(1, settingNumber(m, "ReleaseTicks", 3));
            if (bowSpamTicks >= release) {
                mc.interactionManager.stopUsingItem(mc.player);
                mc.options.useKey.setPressed(false);
                nextBowSpamAt = now + 250L;
                bowSpamTicks = 0;
            }
        }
    }

    private static void autoClicker(MinecraftClient mc, Module m) {
        if (mc.currentScreen != null || mc.interactionManager == null) return;
        if (settingBool(m, "PauseWhenEating", true) && mc.player.isUsingItem()) return;
        if (settingBool(m, "PauseInInventory", true) && mc.currentScreen != null) return;
        String button = settingMode(m, "ClickButton", "Left");
        boolean leftHeld = mc.options.attackKey.isPressed();
        boolean rightHeld = mc.options.useKey.isPressed();
        if (settingBool(m, "OnlyHold", settingBool(m, "HoldToClick", true))
                && !leftHeld && !rightHeld) return;
        if (!leftHeld && !rightHeld) return;
        if (autoClickPauseTicks > 0) { autoClickPauseTicks--; return; }
        long now = System.currentTimeMillis();
        int minCps = Math.max(1, settingNumber(m, "MinCPS", settingNumber(m, "CPS", 12)));
        int maxCps = Math.max(minCps, settingNumber(m, "MaxCPS", minCps));
        boolean jitterClick = settingBool(m, "JitterClick", false);
        int cps = (settingBool(m, "Randomize", true) || jitterClick)
            ? ThreadLocalRandom.current().nextInt(minCps, maxCps + 1) : maxCps;
        if (now < nextAutoClickAt) return;
        long interval = Math.max(1, 1000L / cps);
        if (jitterClick) interval += ThreadLocalRandom.current().nextInt(1, 9);
        nextAutoClickAt = now + interval;
        boolean left = (button.equalsIgnoreCase("Left") || button.equalsIgnoreCase("Both")) && leftHeld;
        boolean right = (button.equalsIgnoreCase("Right") || button.equalsIgnoreCase("Both")) && rightHeld;
        if (left) {
            if (mc.crosshairTarget instanceof EntityHitResult hit) {
                mc.interactionManager.attackEntity(mc.player, hit.getEntity());
                mc.player.swingHand(Hand.MAIN_HAND);
            } else if (mc.crosshairTarget instanceof BlockHitResult hit
                    && !(settingBool(m, "BreakBlocksPause", true) && !mc.world.getBlockState(hit.getBlockPos()).isAir())) {
                mc.interactionManager.updateBlockBreakingProgress(hit.getBlockPos(), hit.getSide());
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
        if (right) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
        if (settingBool(m, "SmartBurst", true)) {
            autoClickBurstCount++;
            int length = Math.max(1, settingNumber(m, "BurstLength", 6));
            if (autoClickBurstCount >= length) {
                autoClickBurstCount = 0;
                autoClickPauseTicks = settingNumber(m, "BurstPauseTicks", 2);
            }
        }
    }

    private static void criticalHits(MinecraftClient mc, Module m) {
        if (!mc.options.attackKey.isPressed() || mc.player.isUsingItem()
                || !(mc.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
        if (settingBool(m, "WeaponOnly", true) && !isWeapon(mc.player.getMainHandStack())) return;
        if (settingBool(m, "OnlyWithSword", false)
                && !(mc.player.getMainHandStack().getItem() instanceof SwordItem)) return;
        if (settingBool(m, "PauseOnLiquid", true)
                && (mc.player.isTouchingWater() || mc.player.isInLava())) return;
        if (settingBool(m, "PauseOnLadder", true) && mc.player.isClimbing()) return;
        if (!mc.player.isOnGround()) return;
        String mode = settingMode(m, "CritMode", "Jump");
        if ("Packet".equalsIgnoreCase(mode)) return;
        mc.player.jump();
    }

    private static void triggerBot(MinecraftClient mc, Module m) {
        if (mc.currentScreen != null || mc.interactionManager == null
                || !(mc.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || target == mc.player || !target.isAlive()) return;
        if (target instanceof PlayerEntity playerTarget && AntiBot.isBot(mc, playerTarget)) return;
        double range = settingNumber(m, "HitRange", 4);
        if (mc.player.distanceTo(target) > range) return;
        if (settingBool(m, "IgnoreInvisible", true) && target.isInvisible()) return;
        if (settingBool(m, "IgnoreTeammates", true) && target instanceof PlayerEntity player
                && mc.player.getScoreboardTeam() != null
                && mc.player.getScoreboardTeam() == player.getScoreboardTeam()) return;
        if (settingBool(m, "RequireWeapon", false) && !isWeapon(mc.player.getMainHandStack())) return;
        float[] rotation = RotationUtils.getRotations(target);
        float yawDelta = Math.abs(RotationUtils.wrapDegrees(rotation[0] - mc.player.getYaw()));
        float pitchDelta = Math.abs(RotationUtils.wrapDegrees(rotation[1] - mc.player.getPitch()));
        int fov = settingNumber(m, "TriggerFov", 18);
        if (yawDelta > fov || pitchDelta > fov) return;
        if (settingBool(m, "CritOnly", settingBool(m, "OnlyWhenCritting", false))
                && (mc.player.isOnGround() || mc.player.fallDistance <= 0.0f)) return;
        int chance = Math.max(0, Math.min(100, settingNumber(m, "HitProbabilityPct", 100)));
        if (ThreadLocalRandom.current().nextInt(100) >= chance) return;
        long now = System.currentTimeMillis();
        long delay = settingNumber(m, "ReactionMs", 40) + settingNumber(m, "ExtraDelayMs", 10)
            + settingNumber(m, "TriggerDelayTicks", 0) * 50L;
        if (now < nextTriggerAt) return;
        nextTriggerAt = now + delay;
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private static void autoTrap(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.currentScreen != null) return;
        double range = Math.min(settingNumber(m, "TrapRange", 4),
            settingNumber(m, "TargetRange", 5));
        PlayerEntity target = getCombatTarget(mc, range, true);
        if (target == null) return;
        BlockPos base = target.getBlockPos();
        int maximum = Math.max(1, Math.min(8, settingNumber(m, "BlocksPerTick", 3)));
        boolean obsidianOnly = settingBool(m, "OnlyObsidian", true);
        String shape = settingMode(m, "TrapShape", "FullCage");
        boolean rotate = settingBool(m, "RotatePlace", false);
        int placed = 0;

        if (rotate) {
            Vec3d aim = new Vec3d(target.getX(), target.getEyeY(), target.getZ())
                .subtract(mc.player.getEyePos());
            float yaw = (float)Math.toDegrees(Math.atan2(aim.z, aim.x)) - 90.0f;
            float pitch = (float)-Math.toDegrees(Math.atan2(aim.y, Math.hypot(aim.x, aim.z)));
            mc.player.setYaw(yaw);
            mc.player.setPitch(pitch);
        }

        for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (placed >= maximum) break;
            if (placeBlockAt(mc, base.offset(direction), obsidianOnly, true)) placed++;
        }

        if ("FullCage".equalsIgnoreCase(shape) && placed < maximum) {
            for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                if (placed >= maximum) break;
                if (placeBlockAt(mc, base.up().offset(direction), obsidianOnly, true)) placed++;
            }
            if (settingBool(m, "TopBlock", true) && placed < maximum
                    && placeBlockAt(mc, base.up(2), obsidianOnly, true)) placed++;
        } else if ("HeadCover".equalsIgnoreCase(shape) && settingBool(m, "TopBlock", true)
                && placed < maximum) {
            if (placeBlockAt(mc, base.up(2), obsidianOnly, true)) placed++;
        } else if ("FeetLock".equalsIgnoreCase(shape) && placed < maximum) {
            if (placeBlockAt(mc, base.down(), obsidianOnly, true)) placed++;
        }

        if (placed > 0) {
            surroundDelay = Math.max(0, settingNumber(m, "DelayTicks", 0));
        }
    }

    private static void burrow(MinecraftClient mc, Module m) {
        if (mc.interactionManager == null || mc.currentScreen != null || !mc.player.isOnGround()) return;
        BlockPos pos = mc.player.getBlockPos();
        if (settingBool(m, "AutoCenter", true)) {
            double targetX = pos.getX() + 0.5;
            double targetZ = pos.getZ() + 0.5;
            double dx = targetX - mc.player.getX();
            double dz = targetZ - mc.player.getZ();
            if (Math.abs(dx) > 0.02 || Math.abs(dz) > 0.02) {
                mc.player.setPosition(mc.player.getX() + dx * 0.35, mc.player.getY(), mc.player.getZ() + dz * 0.35);
                return;
            }
        }
        String choice = settingMode(m, "BlockChoice", "Obsidian");
        net.minecraft.item.Item preferred = switch (choice) {
            case "EnderChest" -> Items.ENDER_CHEST;
            case "Anvil" -> Items.ANVIL;
            default -> Items.OBSIDIAN;
        };
        if (placeBlockAt(mc, pos, false, true, preferred)) {
            mc.player.setVelocity(mc.player.getVelocity().x, settingNumber(m, "RubberbandOffset", 3) * 0.1, mc.player.getVelocity().z);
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

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String settingMode(Module module, String key, String fallback) {
        Setting setting = module.getSetting(key);
        return setting == null ? fallback : setting.getMode();
    }
}
