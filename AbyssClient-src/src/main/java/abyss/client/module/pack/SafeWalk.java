package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.item.BlockItem;

public class SafeWalk extends Module {
    private final Setting sneakAtEdge = addAndReturn(Setting.bool("SneakAtEdge", false));
    private final Setting bridgeOnly = addAndReturn(Setting.bool("BridgeOnly", false));
    private final Setting edgeSneak = addAndReturn(Setting.bool("EdgeSneak", false));
    private final Setting onlyWithBlocks = addAndReturn(Setting.bool("OnlyWithBlocks", false));
    private final Setting edgeMargin = addAndReturn(Setting.number("EdgeMarginPct", 30, 5, 50, 5));

    private boolean controllingSneak;
    private boolean previousSneak;

    public SafeWalk() {
        super("SafeWalk", "Automatically holds sneak near unsupported edges", Category.SURVIVAL);
        setVietnamese("Giữ mép an toàn", "Tự giữ nút cúi khi sắp bước khỏi mép khối");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.options == null) return;
        boolean enabled = sneakAtEdge.isEnabled() || edgeSneak.isEnabled();
        if (!enabled) {
            releaseSneak();
            return;
        }
        if ((bridgeOnly.isEnabled() || onlyWithBlocks.isEnabled())
                && !(mc.player.getMainHandStack().getItem() instanceof BlockItem)
                && !(mc.player.getOffHandStack().getItem() instanceof BlockItem)) {
            releaseSneak();
            return;
        }

        double margin = Math.max(0.05, Math.min(0.45, edgeMargin.getValue() / 100.0));
        boolean unsupported = mc.player.isOnGround()
            && mc.world.isSpaceEmpty(mc.player,
                mc.player.getBoundingBox().offset(0, -0.5, 0).contract(margin, 0, margin));

        if (unsupported) {
            if (!controllingSneak) {
                previousSneak = mc.options.sneakKey.isPressed();
                controllingSneak = true;
            }
            mc.options.sneakKey.setPressed(true);
        } else {
            releaseSneak();
        }
    }

    private void releaseSneak() {
        if (!controllingSneak) return;
        if (mc != null && mc.options != null) mc.options.sneakKey.setPressed(previousSneak);
        controllingSneak = false;
    }

    @Override
    protected void onDisable() {
        releaseSneak();
    }
}
