package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AutoStart extends Module {
    public int targetLogs = 5;
    public int targetMinedBlocks = 64;
    public int scanRadius = 7;

    private int minedCount = 0;
    private boolean craftedTable = false;
    private boolean craftedWoodTools = false;
    private boolean craftedStonePick = false;

    private BlockPos lockedTarget = null;
    private Predicate<BlockState> lockedPredicate = null;
    private boolean waitingForLoot = false;
    private int lootTicks = 0;

    public AutoStart() {
        super("AutoStart", "Locks 1 tree/block until broken & looted before switching, crafts tools, mines 64 blocks to stone & iron age", Category.SURVIVAL);
    }

    @Override
    public void onDisable() {
        clearLockAndKeys();
    }

    private void clearLockAndKeys() {
        lockedTarget = null;
        lockedPredicate = null;
        waitingForLoot = false;
        lootTicks = 0;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.options != null) {
            mc.options.forwardKey.setPressed(false);
            mc.options.jumpKey.setPressed(false);
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            clearLockAndKeys();
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null) return;

        if (waitingForLoot) {
            lootTicks++;
            boolean foundDrop = lootNearbyItem(mc, stack -> true);
            if (!foundDrop || lootTicks > 25) {
                waitingForLoot = false;
                lootTicks = 0;
                lockedTarget = null;
                lockedPredicate = null;
            }
            return;
        }

        int logCount = countMatching(mc, stack -> stack.isIn(ItemTags.LOGS));
        int plankCount = countMatching(mc, stack -> stack.isIn(ItemTags.PLANKS));
        int stoneCount = countMatching(mc, stack -> stack.isOf(Items.COBBLESTONE) || stack.isOf(Items.STONE));
        int ironOreCount = countMatching(mc, stack -> stack.isOf(Items.RAW_IRON) || stack.isOf(Items.IRON_ORE) || stack.isOf(Items.DEEPSLATE_IRON_ORE));

        if (logCount < targetLogs) {
            if (lootNearbyItem(mc, stack -> stack.isIn(ItemTags.LOGS) || stack.isOf(Items.APPLE))) return;
            Predicate<BlockState> logPred = state -> state.isIn(BlockTags.LOGS);
            BlockPos target = getOrLockTarget(mc, logPred);
            if (target != null) {
                mineLockedTarget(mc, target, stack -> stack.isIn(ItemTags.LOGS) || stack.isOf(Items.APPLE) || stack.isIn(ItemTags.SAPLINGS), false);
            } else {
                walkForward(mc);
            }
            return;
        }

        if (!craftedTable) {
            if (plankCount < 4) {
                convertOneLogToPlanks(mc);
            }
            if (countMatching(mc, s -> s.isOf(Items.CRAFTING_TABLE)) > 0) {
                craftedTable = true;
            }
        }

        if (!craftedWoodTools) {
            selectBestToolForStone(mc);
            craftedWoodTools = true;
        }

        if (minedCount < targetMinedBlocks || stoneCount < 11) {
            if (lootNearbyItem(mc, stack -> true)) return;
            Predicate<BlockState> minePred = state ->
                state.isOf(Blocks.IRON_ORE) || state.isOf(Blocks.DEEPSLATE_IRON_ORE)
                || state.isOf(Blocks.COAL_ORE) || state.isOf(Blocks.DEEPSLATE_COAL_ORE)
                || state.isOf(Blocks.STONE) || state.isOf(Blocks.COBBLESTONE) || state.isOf(Blocks.DEEPSLATE);
            BlockPos target = getOrLockTarget(mc, minePred);
            if (target != null) {
                selectBestToolForBlock(mc, mc.world.getBlockState(target));
                int prev = countMatching(mc, s -> s.isOf(Items.COBBLESTONE) || s.isOf(Items.RAW_IRON) || s.isOf(Items.COAL));
                mineLockedTarget(mc, target, stack -> true, false);
                int now = countMatching(mc, s -> s.isOf(Items.COBBLESTONE) || s.isOf(Items.RAW_IRON) || s.isOf(Items.COAL));
                if (now > prev) {
                    minedCount += (now - prev);
                } else if (mc.world.getBlockState(target).isAir()) {
                    minedCount++;
                }
            } else {
                walkForward(mc);
            }
            return;
        }

        if (!craftedStonePick && stoneCount >= 3) {
            selectBestStoneOrIronTool(mc);
            craftedStonePick = true;
        }

        if (ironOreCount > 0) {
            Predicate<BlockState> ironPred = state ->
                state.isOf(Blocks.IRON_ORE) || state.isOf(Blocks.DEEPSLATE_IRON_ORE);
            BlockPos target = getOrLockTarget(mc, ironPred);
            if (target != null) {
                selectBestStoneOrIronTool(mc);
                mineLockedTarget(mc, target, stack -> true, false);
            }
        }
    }

    private BlockPos getOrLockTarget(MinecraftClient mc, Predicate<BlockState> pred) {
        if (lockedTarget != null && lockedPredicate == pred) {
            BlockState cur = mc.world.getBlockState(lockedTarget);
            double distSq = mc.player.squaredDistanceTo(Vec3d.ofCenter(lockedTarget));
            if (!cur.isAir() && pred.test(cur) && distSq <= (scanRadius + 3) * (scanRadius + 3)) {
                return lockedTarget;
            }
            lockedTarget = null;
        }

        BlockPos found = findNearestBlock(mc, pred);
        if (found != null) {
            lockedTarget = found.toImmutable();
            lockedPredicate = pred;
        }
        return lockedTarget;
    }

    private void mineLockedTarget(MinecraftClient mc, BlockPos pos, Predicate<ItemStack> lootFilter, boolean unused) {
        BlockState beforeState = mc.world.getBlockState(pos);
        if (beforeState.isAir()) {
            lockedTarget = null;
            waitingForLoot = true;
            lootTicks = 0;
            return;
        }

        Vec3d center = Vec3d.ofCenter(pos);
        facePos(mc, center);
        double distSq = mc.player.squaredDistanceTo(center);
        if (distSq > 16.0) {
            mc.options.forwardKey.setPressed(true);
            if (mc.player.horizontalCollision) {
                mc.options.jumpKey.setPressed(true);
            }
        } else {
            mc.options.forwardKey.setPressed(false);
            mc.options.jumpKey.setPressed(false);
            mc.interactionManager.updateBlockBreakingProgress(pos, Direction.UP);
            mc.player.swingHand(Hand.MAIN_HAND);

            BlockState afterState = mc.world.getBlockState(pos);
            if (afterState.isAir()) {
                lockedTarget = null;
                waitingForLoot = true;
                lootTicks = 0;
                lootNearbyItem(mc, lootFilter);
            }
        }
    }

    private int countMatching(MinecraftClient mc, Predicate<ItemStack> pred) {
        int total = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (!st.isEmpty() && pred.test(st)) {
                total += st.getCount();
            }
        }
        return total;
    }

    private void convertOneLogToPlanks(MinecraftClient mc) {
        for (int i = 0; i < 9; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (!st.isEmpty() && st.isIn(ItemTags.LOGS)) {
                mc.player.getInventory().setSelectedSlot(i);
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                break;
            }
        }
    }

    private boolean lootNearbyItem(MinecraftClient mc, Predicate<ItemStack> pred) {
        Box box = mc.player.getBoundingBox().expand(scanRadius, 3.0, scanRadius);
        List<ItemEntity> drops = mc.world.getEntitiesByClass(ItemEntity.class, box, e -> e.isAlive() && pred.test(e.getStack()));
        if (drops.isEmpty()) return false;
        ItemEntity target = drops.get(0);
        facePos(mc, target.getEntityPos());
        walkForward(mc);
        return true;
    }

    private BlockPos findNearestBlock(MinecraftClient mc, Predicate<BlockState> pred) {
        BlockPos origin = mc.player.getBlockPos();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -scanRadius; dx <= scanRadius; dx++) {
            for (int dy = -3; dy <= 5; dy++) {
                for (int dz = -scanRadius; dz <= scanRadius; dz++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    BlockState st = mc.world.getBlockState(p);
                    if (pred.test(st)) {
                        double d = p.getSquaredDistance(origin);
                        if (d < bestDist) {
                            bestDist = d;
                            best = p.toImmutable();
                        }
                    }
                }
            }
        }
        return best;
    }

    private void selectBestToolForBlock(MinecraftClient mc, BlockState state) {
        int bestSlot = -1;
        float bestSpeed = 1.0f;
        for (int i = 0; i < 9; i++) {
            float sp = mc.player.getInventory().getStack(i).getMiningSpeedMultiplier(state);
            if (sp > bestSpeed) {
                bestSpeed = sp;
                bestSlot = i;
            }
        }
        if (bestSlot != -1) {
            mc.player.getInventory().setSelectedSlot(bestSlot);
        }
    }

    private void selectBestToolForStone(MinecraftClient mc) {
        selectBestToolForBlock(mc, Blocks.STONE.getDefaultState());
    }

    private void selectBestStoneOrIronTool(MinecraftClient mc) {
        for (int i = 0; i < 9; i++) {
            Item item = mc.player.getInventory().getStack(i).getItem();
            if (item == Items.IRON_PICKAXE || item == Items.STONE_PICKAXE || item == Items.IRON_AXE || item == Items.STONE_AXE) {
                mc.player.getInventory().setSelectedSlot(i);
                return;
            }
        }
        selectBestToolForStone(mc);
    }

    private void facePos(MinecraftClient mc, Vec3d target) {
        Vec3d eyes = mc.player.getEyePos();
        double dx = target.x - eyes.x;
        double dy = target.y - eyes.y;
        double dz = target.z - eyes.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        float pitch = (float) (-(MathHelper.atan2(dy, horiz) * (180.0 / Math.PI)));
        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
    }

    private void walkForward(MinecraftClient mc) {
        mc.options.forwardKey.setPressed(true);
        if (mc.player.horizontalCollision) {
            mc.options.jumpKey.setPressed(true);
        }
    }
}
