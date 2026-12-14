package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

public class OffhandGap extends Module {
    private final Setting gapHealth = addAndReturn(Setting.number("GapHealth", 14, 2, 20, 1));
    private final Setting keepTotem = addAndReturn(Setting.bool("KeepTotem", true));
    private final Setting requireSword = addAndReturn(Setting.bool("RequireSwordInHand", true));
    private final Setting preferEnchanted = addAndReturn(Setting.bool("PreferEnchantedGap", true));
    private final Setting stopAtFullAbsorption = addAndReturn(Setting.bool("StopAtFullAbsorption", true));

    public OffhandGap() {
        super("OffhandGap", "Moves a golden apple to the offhand when health is low", Category.PVP);
        setVietnamese("Táo vàng tay trái", "Tự chuyển táo vàng vào tay phụ khi máu thấp và trả Totem khi an toàn");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.interactionManager == null) return;
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;

        ItemStack offhand = mc.player.getOffHandStack();
        boolean weaponReady = !requireSword.isEnabled()
            || mc.player.getMainHandStack().getItem() instanceof SwordItem
            || mc.player.getMainHandStack().getItem() instanceof AxeItem;
        boolean needGap = weaponReady && mc.player.getHealth() <= gapHealth.getValue()
            && !(stopAtFullAbsorption.isEnabled() && mc.player.getAbsorptionAmount() >= 8.0f);

        if (needGap) {
            if (offhand.isOf(Items.GOLDEN_APPLE) || offhand.isOf(Items.ENCHANTED_GOLDEN_APPLE)) return;
            int appleSlot = findAppleSlot();
            if (appleSlot >= 0) swapToOffhand(appleSlot);
            return;
        }

        if (keepTotem.isEnabled() && !offhand.isOf(Items.TOTEM_OF_UNDYING)) {
            int totemSlot = findHotbarOrInventory(Items.TOTEM_OF_UNDYING);
            if (totemSlot >= 0) swapToOffhand(totemSlot);
        }
    }

    private int findAppleSlot() {
        if (preferEnchanted.isEnabled()) {
            int enchanted = findHotbarOrInventory(Items.ENCHANTED_GOLDEN_APPLE);
            if (enchanted >= 0) return enchanted;
        }
        return findHotbarOrInventory(Items.GOLDEN_APPLE);
    }

    private int findHotbarOrInventory(net.minecraft.item.Item item) {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) return i;
        }
        return -1;
    }

    private void swapToOffhand(int inventoryIndex) {
        int slotId = inventoryIndex < 9 ? 36 + inventoryIndex : inventoryIndex;
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
            slotId, 40, SlotActionType.SWAP, mc.player);
    }
}
