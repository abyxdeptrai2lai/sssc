package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class ChestStealer extends Module {
    private final Setting lootDelaySetting = addAndReturn(Setting.number("LootDelay", 2, 0, 15, 1));
    private final Setting autoCloseSetting = addAndReturn(Setting.bool("AutoClose", true));

    private int waitTicks = 0;

    public ChestStealer() {
        super("ChestStealer", "Quickly loots open container slots", Category.SURVIVAL);
        addSetting(Setting.number("StealDelayMs", 60, 0, 400, 10));
        addSetting(Setting.number("RandomJitterMs", 25, 0, 150, 5));
        addSetting(Setting.bool("AutoCloseEmpty", true));
        addSetting(Setting.bool("SkipTrashItems", false));
        addSetting(Setting.bool("SilentSteal", false));
        setVietnamese("Lấy đồ rương nhanh", "Tự chuyển vật phẩm từ rương đang mở vào túi");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }
        if (!(mc.currentScreen instanceof GenericContainerScreen container)) return;
        GenericContainerScreenHandler handler = container.getScreenHandler();
        int rows = handler.getRows();
        int totalSlots = rows * 9;

        for (int i = 0; i < totalSlots; i++) {
            if (!handler.getSlot(i).getStack().isEmpty()) {
                mc.interactionManager.clickSlot(handler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                waitTicks = Math.max(1, lootDelaySetting.getValue());
                return;
            }
        }

        if (autoCloseSetting.isEnabled()) {
            mc.player.closeHandledScreen();
        }
    }
}
