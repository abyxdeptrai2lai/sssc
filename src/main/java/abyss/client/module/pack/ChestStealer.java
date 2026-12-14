package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import java.util.concurrent.ThreadLocalRandom;

public class ChestStealer extends Module {
    private final Setting lootDelaySetting = addAndReturn(Setting.number("LootDelay", 2, 0, 15, 1));
    private final Setting autoCloseSetting = addAndReturn(Setting.bool("AutoClose", true));

    private int waitTicks = 0;
    private long nextStealAt = 0L;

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
        if (!(mc.currentScreen instanceof GenericContainerScreen container)) {
            waitTicks = 0;
            nextStealAt = 0L;
            return;
        }
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }
        if (System.currentTimeMillis() < nextStealAt) return;
        GenericContainerScreenHandler handler = container.getScreenHandler();
        int rows = handler.getRows();
        int totalSlots = rows * 9;

        for (int i = 0; i < totalSlots; i++) {
            ItemStack stack = handler.getSlot(i).getStack();
            if (stack.isEmpty()) continue;
            if (settingBool("SkipTrashItems", false) && isTrash(stack)) continue;
            mc.interactionManager.clickSlot(handler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
            waitTicks = Math.max(0, lootDelaySetting.getValue());
            int baseMs = settingNumber("StealDelayMs", 60);
            int jitterMs = settingNumber("RandomJitterMs", 25);
            int jitter = jitterMs > 0 ? ThreadLocalRandom.current().nextInt(jitterMs + 1) : 0;
            nextStealAt = System.currentTimeMillis() + Math.max(baseMs, waitTicks * 50L) + jitter;
            return;
        }

        if (autoCloseSetting.isEnabled() && settingBool("AutoCloseEmpty", true)) {
            mc.player.closeHandledScreen();
        }
    }

    private boolean settingBool(String name, boolean fallback) {
        Setting setting = getSetting(name);
        return setting == null ? fallback : setting.isEnabled();
    }

    private int settingNumber(String name, int fallback) {
        Setting setting = getSetting(name);
        return setting == null ? fallback : setting.getValue();
    }

    private boolean isTrash(ItemStack stack) {
        return stack.isOf(net.minecraft.item.Items.ROTTEN_FLESH)
            || stack.isOf(net.minecraft.item.Items.POISONOUS_POTATO)
            || stack.isOf(net.minecraft.item.Items.SPIDER_EYE)
            || stack.isOf(net.minecraft.item.Items.STRING)
            || stack.isOf(net.minecraft.item.Items.BONE);
    }
}
