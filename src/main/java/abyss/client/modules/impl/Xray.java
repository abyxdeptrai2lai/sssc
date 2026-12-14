package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public class Xray extends Module {
    private static volatile Xray INSTANCE;

    public boolean coalOre = true;
    public boolean ironOre = true;
    public boolean goldOre = true;
    public boolean diamondOre = true;
    public boolean emeraldOre = true;
    public boolean lapisOre = true;
    public boolean redstoneOre = true;
    public boolean copperOre = false;
    public boolean quartzAndDebris = true;
    public boolean chests = true;
    public boolean spawners = true;

    public Xray() {
        super("Xray", "Per-ore Xray filter hiding terrain junk", Category.ESP);
        INSTANCE = this;
    }

    public static Xray getInstance() {
        return INSTANCE;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    public static boolean isAllowed(BlockState state) {
        if (state == null || state.isAir()) return false;
        Xray inst = INSTANCE;
        Block b = state.getBlock();

        if (inst == null) {
            return b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE
                || b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE
                || b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE || b == Blocks.NETHER_GOLD_ORE
                || b == Blocks.COAL_ORE || b == Blocks.DEEPSLATE_COAL_ORE
                || b == Blocks.ANCIENT_DEBRIS || b == Blocks.CHEST || b == Blocks.SPAWNER;
        }

        if (inst.coalOre && (b == Blocks.COAL_ORE || b == Blocks.DEEPSLATE_COAL_ORE)) return true;
        if (inst.ironOre && (b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE)) return true;
        if (inst.goldOre && (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE || b == Blocks.NETHER_GOLD_ORE)) return true;
        if (inst.diamondOre && (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE)) return true;
        if (inst.emeraldOre && (b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE)) return true;
        if (inst.lapisOre && (b == Blocks.LAPIS_ORE || b == Blocks.DEEPSLATE_LAPIS_ORE)) return true;
        if (inst.redstoneOre && (b == Blocks.REDSTONE_ORE || b == Blocks.DEEPSLATE_REDSTONE_ORE)) return true;
        if (inst.copperOre && (b == Blocks.COPPER_ORE || b == Blocks.DEEPSLATE_COPPER_ORE)) return true;
        if (inst.quartzAndDebris && (b == Blocks.NETHER_QUARTZ_ORE || b == Blocks.ANCIENT_DEBRIS)) return true;
        if (inst.chests && (b == Blocks.CHEST || b == Blocks.TRAPPED_CHEST)) return true;
        if (inst.spawners && b == Blocks.SPAWNER) return true;
        return false;
    }

    public static boolean shouldHide(BlockState state) {
        if (!isActive() || state == null || state.isAir()) return false;
        if (isAllowed(state)) return false;
        Block b = state.getBlock();
        return b == Blocks.STONE || b == Blocks.DIRT || b == Blocks.NETHERRACK
            || b == Blocks.DEEPSLATE || b == Blocks.SAND || b == Blocks.RED_SAND
            || b == Blocks.GRAVEL || b == Blocks.GRASS_BLOCK || b == Blocks.COBBLESTONE;
    }

    @Override
    public void onTick() {
    }
}
