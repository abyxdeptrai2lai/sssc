package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public class NoSlow extends Module {
    private static NoSlow instance;
    public static boolean shouldCancelItemSlowdown(ClientPlayerEntity player) {
        if (instance == null || !instance.isEnabled() || player == null || !player.isUsingItem()) return false;
        ItemStack active = player.getActiveItem();
        if (active.isEmpty()) return false;
        boolean food = active.contains(DataComponentTypes.FOOD);
        if (food && (enabled("NoSlowEat", true) || enabled("EatingNoSlow", true))) return true;
        if (active.isOf(Items.SHIELD)
                && (enabled("NoSlowShield", true) || enabled("ShieldNoSlow", true))) return true;
        return (active.getItem() instanceof BowItem || active.getItem() instanceof CrossbowItem)
            && enabled("BowNoSlow", true);
    }
    public static boolean shouldCancelBlockSlowdown(BlockState state) {
        if (instance == null || !instance.isEnabled() || state == null) return false;
        boolean cobweb = state.isOf(Blocks.COBWEB)
            && (enabled("NoSlowWeb", true) || enabled("CobwebNoSlow", true));
        boolean soulSand = (state.isOf(Blocks.SOUL_SAND) || state.isOf(Blocks.SOUL_SOIL))
            && enabled("SoulSandNoSlow", true);
        return cobweb || soulSand;
    }
    private static boolean enabled(String name, boolean fallback) {
        Setting setting = instance == null ? null : instance.getSetting(name);
        return setting == null ? fallback : setting.isEnabled();
    }
    private final Setting s0 = addAndReturn(Setting.bool("NoSlowEat", true));
    private final Setting s1 = addAndReturn(Setting.bool("NoSlowShield", true));
    private final Setting s2 = addAndReturn(Setting.bool("NoSlowWeb", true));

    public NoSlow() {
        super("NoSlow", "NoSlow (SURVIVAL)", Category.SURVIVAL);
        instance = this;
        addSetting(Setting.bool("EatingNoSlow", true));
        addSetting(Setting.bool("ShieldNoSlow", true));
        addSetting(Setting.bool("BowNoSlow", true));
        addSetting(Setting.bool("SoulSandNoSlow", true));
        addSetting(Setting.bool("CobwebNoSlow", true));
        addSetting(Setting.bool("StrictNCPBypass", false));
        setVietnamese("Chống làm chậm", "Tùy chỉnh chi tiết cho Chống làm chậm (NoSlow)");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
