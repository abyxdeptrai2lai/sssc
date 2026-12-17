package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/** AutoTotem V2: swaps a totem from inventory into the offhand when needed. */
public final class AutoTotemV2 extends Module {
    private static final int OFFHAND_CONTAINER_SLOT = 45;

    private final Setting onlyWhenLowHealth = addAndReturn(Setting.bool("OnlyWhenLowHealth", false));
    private final Setting healthThreshold = addAndReturn(Setting.number("HealthThreshold", 16, 1, 36, 1));
    private final Setting allowReplaceOffhand = addAndReturn(Setting.bool("ReplaceOffhandItem", true));
    private final Setting pauseInScreen = addAndReturn(Setting.bool("PauseInInventory", true));

    public AutoTotemV2() {
        super("AutoTotem V2", "Automatically equips a Totem of Undying in the offhand", Category.PVP);
        setVietnamese("AutoTotem V2", "Tự động đưa Totem vào tay phụ khi cần");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.interactionManager == null) return;
        if (pauseInScreen.isEnabled() && mc.currentScreen != null) return;

        ItemStack offhand = mc.player.getOffHandStack();
        if (offhand.isOf(Items.TOTEM_OF_UNDYING)) return;

        if (onlyWhenLowHealth.isEnabled()
                && mc.player.getHealth() + mc.player.getAbsorptionAmount() > healthThreshold.getValue()) {
            return;
        }
        if (!allowReplaceOffhand.isEnabled() && !offhand.isEmpty()) return;

        int inventoryIndex = findTotem();
        if (inventoryIndex < 0) return;

        int containerSlot = inventoryIndex < 9 ? 36 + inventoryIndex : inventoryIndex;
        int syncId = mc.player.playerScreenHandler.syncId;

        // Three clicks complete the swap and return the previous offhand item
        // to the totem's original inventory slot, leaving the cursor empty.
        mc.interactionManager.clickSlot(syncId, containerSlot, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(syncId, OFFHAND_CONTAINER_SLOT, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(syncId, containerSlot, 0, SlotActionType.PICKUP, mc.player);
    }

    private int findTotem() {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) return i;
        }
        return -1;
    }
}
