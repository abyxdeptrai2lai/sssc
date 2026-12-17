package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public final class XRay extends Module {
    private final Setting diamond = addAndReturn(Setting.bool("Diamond", true));
    private final Setting ancientDebris = addAndReturn(Setting.bool("AncientDebris", true));
    private final Setting gold = addAndReturn(Setting.bool("Gold", false));
    private final Setting iron = addAndReturn(Setting.bool("Iron", false));
    private final Setting emerald = addAndReturn(Setting.bool("Emerald", false));
    private final Setting redstone = addAndReturn(Setting.bool("Redstone", false));
    private final Setting lapis = addAndReturn(Setting.bool("Lapis", false));
    private final Setting coal = addAndReturn(Setting.bool("Coal", false));

    public XRay() {
        super("XRay", "Shows selected ore blocks by hiding other block models", Category.ESP);
        setVietnamese("X-Ray", "Hiển thị quặng đã chọn bằng cách ẩn các khối khác");
    }

    private Setting addAndReturn(Setting setting) { addSetting(setting); return setting; }

    public static boolean shouldRender(BlockState state) {
        XRay module = getInstance();
        if (module == null || !module.isEnabled()) return true;
        return (module.diamond.isEnabled() && (state.isOf(Blocks.DIAMOND_ORE) || state.isOf(Blocks.DEEPSLATE_DIAMOND_ORE)))
            || (module.ancientDebris.isEnabled() && state.isOf(Blocks.ANCIENT_DEBRIS))
            || (module.gold.isEnabled() && (state.isOf(Blocks.GOLD_ORE) || state.isOf(Blocks.DEEPSLATE_GOLD_ORE) || state.isOf(Blocks.NETHER_GOLD_ORE)))
            || (module.iron.isEnabled() && (state.isOf(Blocks.IRON_ORE) || state.isOf(Blocks.DEEPSLATE_IRON_ORE)))
            || (module.emerald.isEnabled() && (state.isOf(Blocks.EMERALD_ORE) || state.isOf(Blocks.DEEPSLATE_EMERALD_ORE)))
            || (module.redstone.isEnabled() && (state.isOf(Blocks.REDSTONE_ORE) || state.isOf(Blocks.DEEPSLATE_REDSTONE_ORE)))
            || (module.lapis.isEnabled() && (state.isOf(Blocks.LAPIS_ORE) || state.isOf(Blocks.DEEPSLATE_LAPIS_ORE)))
            || (module.coal.isEnabled() && (state.isOf(Blocks.COAL_ORE) || state.isOf(Blocks.DEEPSLATE_COAL_ORE)));
    }

    private static XRay getInstance() {
        for (var module : abyss.client.module.ModuleManager.getInstance().getModules()) {
            if (module instanceof XRay xray) return xray;
        }
        return null;
    }

    @Override
    protected void onEnable() {
        if (mc != null && mc.worldRenderer != null) mc.worldRenderer.reload();
    }

    @Override
    protected void onDisable() {
        if (mc != null && mc.worldRenderer != null) mc.worldRenderer.reload();
    }
}
