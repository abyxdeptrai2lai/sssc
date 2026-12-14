package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;
import java.util.Comparator;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AutoStart extends Module {
    private final Setting combineXraySetting = addAndReturn(Setting.bool("CombineXray", true));
    private final Setting fightMobsSetting = addAndReturn(Setting.bool("FightMobs", true));
    private final Setting autoEquipToolSetting = addAndReturn(Setting.bool("AutoEquipTool", true));
    private final Setting autoWalkToBlockSetting = addAndReturn(Setting.bool("AutoWalkToBlock", true));
    private final Setting targetLogsSetting = addAndReturn(Setting.number("TargetLogs", 64, 8, 128, 8));
    private final Setting targetStoneSetting = addAndReturn(Setting.number("TargetStone", 32, 8, 128, 8));
    private final Setting scanRangeSetting = addAndReturn(Setting.number("ScanRange", 18, 6, 36, 2));
    private final Setting mobRangeSetting = addAndReturn(Setting.number("MobRange", 5, 2, 8, 1));

    private BlockPos currentTarget = null;
    private int scanCooldown = 0;
    private int attackCooldown = 0;
    private boolean previousForwardPressed;
    private int previousSelectedSlot = -1;
    private float previousYaw;
    private float previousPitch;
    private boolean capturedPlayerState;
    private boolean enabledXrayByAutoStart;

    public AutoStart() {
        super("AutoStart", "Chops wood, mines stone, hunts ores with Xray, and fights nearby hostile mobs", Category.SURVIVAL);
        setVietnamese("Khởi đầu tự động", "Tự chặt gỗ, đào đá, kết hợp Xray tìm quặng và đánh quái");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    protected void onEnable() {
        currentTarget = null;
        scanCooldown = 0;
        attackCooldown = 0;
        enabledXrayByAutoStart = false;
        capturedPlayerState = mc != null && mc.player != null && mc.options != null;
        if (capturedPlayerState) {
            previousForwardPressed = mc.options.forwardKey.isPressed();
            previousSelectedSlot = mc.player.getInventory().selectedSlot;
            previousYaw = mc.player.getYaw();
            previousPitch = mc.player.getPitch();
        }
        if (combineXraySetting.isEnabled()) {
            ensureXrayEnabled();
        }
    }

    @Override
    protected void onDisable() {
        currentTarget = null;
        if (mc != null && mc.options != null && capturedPlayerState) {
            mc.options.forwardKey.setPressed(previousForwardPressed);
        }
        if (mc != null && mc.player != null && capturedPlayerState) {
            if (previousSelectedSlot >= 0 && previousSelectedSlot < 9) {
                mc.player.getInventory().selectedSlot = previousSelectedSlot;
            }
            mc.player.setYaw(previousYaw);
            mc.player.setPitch(previousPitch);
        }
        if (enabledXrayByAutoStart) {
            for (Module m : ModuleManager.getInstance().getModules()) {
                if (m instanceof Xray xray && xray.isEnabled()) {
                    xray.toggle();
                    break;
                }
            }
        }
        enabledXrayByAutoStart = false;
        capturedPlayerState = false;
        previousSelectedSlot = -1;
        if (mc != null && mc.interactionManager != null) {
            mc.interactionManager.cancelBlockBreaking();
        }
    }

    private void ensureXrayEnabled() {
        for (Module m : ModuleManager.getInstance().getModules()) {
            if (m instanceof Xray xray && !xray.isEnabled()) {
                xray.toggle();
                enabledXrayByAutoStart = true;
                break;
            }
        }
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null) return;

        if (combineXraySetting.isEnabled()) {
            ensureXrayEnabled();
        }
        if (attackCooldown > 0) attackCooldown--;

        if (fightMobsSetting.isEnabled() && tryFightNearbyMob()) {
            return;
        }

        int logs = countLogs();
        int stones = countStone();
        boolean hasStonePick = hasPickOfTier("stone") || hasPickOfTier("iron") || hasPickOfTier("diamond") || hasPickOfTier("netherite");
        boolean hasIronPick = hasPickOfTier("iron") || hasPickOfTier("diamond") || hasPickOfTier("netherite");
        boolean hasDiamondPick = hasPickOfTier("diamond") || hasPickOfTier("netherite");

        GoalStage stage;
        if (logs < targetLogsSetting.getValue()) {
            stage = GoalStage.WOOD;
        } else if (stones < targetStoneSetting.getValue() || !hasStonePick) {
            stage = GoalStage.STONE;
        } else if (!hasIronPick) {
            stage = GoalStage.COAL_AND_IRON;
        } else if (!hasDiamondPick) {
            stage = GoalStage.DIAMOND;
        } else {
            stage = GoalStage.COAL_AND_IRON;
        }

        if (currentTarget != null && !isValidForStage(currentTarget, stage)) {
            currentTarget = null;
        }

        if (currentTarget == null) {
            if (scanCooldown > 0) {
                scanCooldown--;
                return;
            }
            currentTarget = findTargetForStage(stage);
            scanCooldown = 3;
            if (currentTarget == null) {
                if (mc.options != null) mc.options.forwardKey.setPressed(false);
                return;
            }
        }

        Vec3d center = Vec3d.ofCenter(currentTarget);
        double distSq = mc.player.getEyePos().squaredDistanceTo(center);
        lookAt(center);

        if (distSq > 20.0) {
            if (autoWalkToBlockSetting.isEnabled() && mc.options != null) {
                mc.options.forwardKey.setPressed(true);
                if (mc.player.horizontalCollision && mc.player.isOnGround()) {
                    mc.player.jump();
                }
            }
            return;
        } else if (autoWalkToBlockSetting.isEnabled() && mc.options != null) {
            mc.options.forwardKey.setPressed(false);
        }

        if (autoEquipToolSetting.isEnabled()) {
            equipBestToolFor(mc.world.getBlockState(currentTarget));
        }

        Direction face = Direction.getFacing(
            mc.player.getX() - center.x,
            mc.player.getEyeY() - center.y,
            mc.player.getZ() - center.z
        );
        mc.interactionManager.updateBlockBreakingProgress(currentTarget, face);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    public enum GoalStage {
        WOOD,
        STONE,
        COAL_AND_IRON,
        DIAMOND
    }

    private boolean tryFightNearbyMob() {
        double range = mobRangeSetting.getValue();
        Entity target = mc.world.getOtherEntities(mc.player, mc.player.getBoundingBox().expand(range),
            e -> e instanceof HostileEntity && e.isAlive() && mc.player.canSee(e))
            .stream()
            .min(Comparator.comparingDouble(e -> mc.player.squaredDistanceTo(e)))
            .orElse(null);

        if (target == null) return false;
        if (mc.options != null) mc.options.forwardKey.setPressed(false);
        lookAt(target.getBoundingBox().getCenter());
        if (autoEquipToolSetting.isEnabled()) equipBestWeapon();
        if (attackCooldown <= 0 && mc.player.getAttackCooldownProgress(0.5f) >= 0.85f) {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
            attackCooldown = 6;
        }
        return true;
    }

    private void equipBestWeapon() {
        int bestSlot = -1;
        float best = 0f;
        for (int i = 0; i < 9; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            float sc = (st.getItem() instanceof SwordItem) ? 6f : ((st.getItem() instanceof AxeItem) ? 5f : 0f);
            if (sc > best) {
                best = sc;
                bestSlot = i;
            }
        }
        if (bestSlot != -1) mc.player.getInventory().selectedSlot = bestSlot;
    }

    private boolean isValidForStage(BlockPos pos, GoalStage stage) {
        BlockState st = mc.world.getBlockState(pos);
        if (st.isAir()) return false;
        return switch (stage) {
            case WOOD -> st.isIn(BlockTags.LOGS);
            case STONE -> isStone(st.getBlock());
            case COAL_AND_IRON -> isCoalOrIronOre(st.getBlock());
            case DIAMOND -> isDiamondOre(st.getBlock());
        };
    }

    private BlockPos findTargetForStage(GoalStage stage) {
        if (combineXraySetting.isEnabled() && (stage == GoalStage.COAL_AND_IRON || stage == GoalStage.DIAMOND)) {
            for (Module m : ModuleManager.getInstance().getModules()) {
                if (m instanceof Xray xray && xray.isEnabled()) {
                    BlockPos bestXray = null;
                    double bestD = Double.MAX_VALUE;
                    for (BlockPos p : xray.getFoundOres()) {
                        if (mc.world.getBlockState(p).isAir()) continue;
                        Block b = mc.world.getBlockState(p).getBlock();
                        boolean ok = (stage == GoalStage.COAL_AND_IRON && isCoalOrIronOre(b))
                            || (stage == GoalStage.DIAMOND && isDiamondOre(b));
                        if (!ok) continue;
                        double d = mc.player.getBlockPos().getSquaredDistance(p);
                        if (d < bestD) {
                            bestD = d;
                            bestXray = p;
                        }
                    }
                    if (bestXray != null) return bestXray;
                }
            }
        }

        BlockPos origin = mc.player.getBlockPos();
        int r = scanRangeSetting.getValue();
        int minY = (stage == GoalStage.DIAMOND) ? Math.max(mc.world.getBottomY(), origin.getY() - 28) : Math.max(mc.world.getBottomY(), origin.getY() - 8);
        int maxY = Math.min(mc.world.getTopY() - 1, origin.getY() + 12);

        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -r; dx <= r; dx++) {
            for (int y = minY; y <= maxY; y++) {
                for (int dz = -r; dz <= r; dz++) {
                    BlockPos p = new BlockPos(origin.getX() + dx, y, origin.getZ() + dz);
                    BlockState st = mc.world.getBlockState(p);
                    if (st.isAir()) continue;
                    boolean match = switch (stage) {
                        case WOOD -> st.isIn(BlockTags.LOGS);
                        case STONE -> isStone(st.getBlock());
                        case COAL_AND_IRON -> isCoalOrIronOre(st.getBlock());
                        case DIAMOND -> isDiamondOre(st.getBlock());
                    };
                    if (!match) continue;
                    double d = origin.getSquaredDistance(p);
                    if (d < bestDist) {
                        bestDist = d;
                        best = p;
                    }
                }
            }
        }
        return best;
    }

    private boolean isStone(Block b) {
        return b == Blocks.STONE || b == Blocks.COBBLESTONE || b == Blocks.DEEPSLATE
            || b == Blocks.COBBLED_DEEPSLATE || b == Blocks.ANDESITE || b == Blocks.DIORITE || b == Blocks.GRANITE;
    }

    private boolean isCoalOrIronOre(Block b) {
        return b == Blocks.COAL_ORE || b == Blocks.DEEPSLATE_COAL_ORE
            || b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE;
    }

    private boolean isDiamondOre(Block b) {
        return b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE;
    }

    private void equipBestToolFor(BlockState state) {
        boolean wantAxe = state.isIn(BlockTags.LOGS);
        int bestSlot = -1;
        float bestSpeed = 1.0f;
        for (int i = 0; i < 9; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            if (wantAxe && st.getItem() instanceof AxeItem) {
                float sp = st.getMiningSpeedMultiplier(state);
                if (sp > bestSpeed) { bestSpeed = sp; bestSlot = i; }
            } else if (!wantAxe && st.getItem() instanceof PickaxeItem) {
                float sp = st.getMiningSpeedMultiplier(state);
                if (sp > bestSpeed) { bestSpeed = sp; bestSlot = i; }
            }
        }
        if (bestSlot != -1) mc.player.getInventory().selectedSlot = bestSlot;
    }

    private void lookAt(Vec3d target) {
        Vec3d eye = mc.player.getEyePos();
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double distXZ = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        float pitch = (float) -(MathHelper.atan2(dy, distXZ) * (180.0 / Math.PI));
        mc.player.setYaw(yaw);
        mc.player.setPitch(MathHelper.clamp(pitch, -89.0f, 89.0f));
    }

    private int countLogs() {
        int total = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (!st.isEmpty() && st.getItem().toString().contains("log")) total += st.getCount();
        }
        return total;
    }

    private int countStone() {
        int total = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.isOf(Items.COBBLESTONE) || st.isOf(Items.STONE) || st.isOf(Items.COBBLED_DEEPSLATE)) total += st.getCount();
        }
        return total;
    }

    private boolean hasPickOfTier(String tier) {
        for (int i = 0; i < 36; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (!st.isEmpty() && st.getItem() instanceof PickaxeItem && st.getItem().toString().toLowerCase().contains(tier)) {
                return true;
            }
        }
        return false;
    }
}
