package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class AutoEat extends Module {
    private final Setting hungerThreshold = addAndReturn(Setting.number("HungerThreshold", 16, 2, 20, 1));
    private final Setting healthThreshold = addAndReturn(Setting.number("HealthThreshold", 14, 1, 20, 1));
    private final Setting eatInInventory = addAndReturn(Setting.bool("EatInInventory", false));
    private final Setting avoidPoisonFood = addAndReturn(Setting.bool("AvoidPoisonFood", true));
    private final Setting avoidRawFood = addAndReturn(Setting.bool("AvoidRawFood", false));
    private final Setting eatCooldown = addAndReturn(Setting.number("EatCooldown", 2, 0, 10, 1));
    private final Setting switchDelay = addAndReturn(Setting.number("SwitchDelay", 0, 0, 6, 1));

    private int previousSlot = -1;
    private boolean eating;
    private int waitTicks;

    public AutoEat() {
        super("AutoEat", "Automatically selects and eats suitable food", Category.SURVIVAL);
        setVietnamese("Tự động ăn", "Tự tìm thức ăn trong hotbar hoặc túi đồ và ăn khi đói hoặc ít máu");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null || mc.options == null) return;
        boolean needsFood = mc.player.getHungerManager().getFoodLevel() <= hungerThreshold.getValue()
            || mc.player.getHealth() <= healthThreshold.getValue();
        if (!needsFood) {
            if (eating) stopEating();
            return;
        }
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        int foodSlot = findBestFoodSlot();
        if (foodSlot < 0) {
            if (eating) stopEating();
            return;
        }

        if (!eating) {
            previousSlot = mc.player.getInventory().selectedSlot;
            eating = true;
        }

        if (foodSlot >= 9) {
            int targetHotbar = findHotbarSlotForFood();
            if (targetHotbar < 0) return;
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                foodSlot, targetHotbar, SlotActionType.SWAP, mc.player);
            foodSlot = targetHotbar;
            waitTicks = switchDelay.getValue();
            if (waitTicks > 0) return;
        }

        mc.player.getInventory().selectedSlot = foodSlot;
        mc.options.useKey.setPressed(true);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        waitTicks = eatCooldown.getValue();
    }

    private int findBestFoodSlot() {
        int bestSlot = -1;
        int bestNutrition = -1;
        int end = eatInInventory.isEnabled() ? 36 : 9;
        for (int i = 0; i < end; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;
            var food = stack.get(net.minecraft.component.DataComponentTypes.FOOD);
            if (food == null) continue;
            if (avoidPoisonFood.isEnabled() && !food.effects().isEmpty()) continue;
            if (avoidRawFood.isEnabled() && isRawFood(stack)) continue;
            int nutrition = food.nutrition();
            if (nutrition > bestNutrition) {
                bestNutrition = nutrition;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    private boolean isRawFood(ItemStack stack) {
        return stack.isOf(Items.BEEF) || stack.isOf(Items.PORKCHOP)
            || stack.isOf(Items.CHICKEN) || stack.isOf(Items.MUTTON)
            || stack.isOf(Items.RABBIT) || stack.isOf(Items.COD) || stack.isOf(Items.SALMON);
    }

    private int findHotbarSlotForFood() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) return i;
        }
        return mc.player.getInventory().selectedSlot;
    }

    private void stopEating() {
        if (mc == null || mc.player == null || mc.options == null) return;
        mc.options.useKey.setPressed(false);
        if (previousSlot >= 0 && previousSlot < 9) mc.player.getInventory().selectedSlot = previousSlot;
        previousSlot = -1;
        eating = false;
        waitTicks = 0;
    }

    @Override
    protected void onDisable() {
        stopEating();
    }
}
