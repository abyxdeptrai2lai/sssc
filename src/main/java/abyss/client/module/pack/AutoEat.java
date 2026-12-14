package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.util.Hand;

public class AutoEat extends Module {
    private final Setting hungerThresholdSetting = addAndReturn(Setting.number("HungerThreshold", 16, 2, 20, 1));
    private final Setting healthThresholdSetting = addAndReturn(Setting.number("HealthThreshold", 14, 1, 20, 1));
    private final Setting eatInInventorySetting = addAndReturn(Setting.bool("EatInInventory", false));
    private final Setting avoidPoisonFoodSetting = addAndReturn(Setting.bool("AvoidPoisonFood", true));
    private final Setting avoidRawFoodSetting = addAndReturn(Setting.bool("AvoidRawFood", false));
    private final Setting eatCooldownSetting = addAndReturn(Setting.number("EatCooldown", 2, 0, 10, 1));

    private int prevSlot = -1;
    private boolean eating = false;
    private int waitTicks = 0;

    public AutoEat() {
        super("AutoEat", "Automatically switches to food and eats when hunger or health drops (Meteor logic)", Category.SURVIVAL);
        addSetting(Setting.number("HungerTrigger", 16, 1, 20, 1));
        addSetting(Setting.number("HealthTrigger", 14, 1, 20, 1));
        addSetting(Setting.bool("PreferGapples", true));
        addSetting(Setting.bool("IgnorePoison", true));
        addSetting(Setting.bool("PauseKillAura", true));
        addSetting(Setting.bool("PauseAutoMine", true));
        addSetting(Setting.number("SwitchDelay", 0, 0, 6, 1));
        setVietnamese("Tự động ăn", "Tự tìm thức ăn trong thanh dưới và ăn khi đói hoặc tụt máu");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null
                && (!eatInInventorySetting.isEnabled() || !(mc.currentScreen instanceof InventoryScreen))) return;
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        boolean needsFood = mc.player.getHungerManager().getFoodLevel() <= hungerThresholdSetting.getValue()
            || mc.player.getHealth() <= healthThresholdSetting.getValue();

        if (!needsFood) {
            if (eating) {
                stopEating();
            }
            return;
        }

        int foodSlot = findBestFoodSlot();
        if (foodSlot == -1) {
            if (eating) stopEating();
            return;
        }

        if (!eating) {
            prevSlot = mc.player.getInventory().selectedSlot;
            eating = true;
        }

        mc.player.getInventory().selectedSlot = foodSlot;
        mc.options.useKey.setPressed(true);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        waitTicks = Math.max(0, eatCooldownSetting.getValue());
    }

    private void stopEating() {
        mc.options.useKey.setPressed(false);
        if (prevSlot >= 0 && prevSlot < 9 && mc.player != null) {
            mc.player.getInventory().selectedSlot = prevSlot;
        }
        prevSlot = -1;
        eating = false;
    }

    @Override
    protected void onDisable() {
        if (mc != null && mc.options != null) {
            stopEating();
        }
    }

    private boolean isRawFood(net.minecraft.item.Item item) {
        return item == Items.BEEF || item == Items.PORKCHOP || item == Items.CHICKEN
            || item == Items.MUTTON || item == Items.RABBIT || item == Items.COD
            || item == Items.SALMON || item == Items.POTATO;
    }

    private int findBestFoodSlot() {
        if (mc == null || mc.player == null) return -1;
        int bestSlot = -1;
        int bestNutrition = -1;
        boolean preferGapples = getSetting("PreferGapples") != null && getSetting("PreferGapples").isEnabled()
            && mc.player.getHealth() <= healthThresholdSetting.getValue();
        for (int i = 0; i < 9; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            var foodComp = st.get(net.minecraft.component.DataComponentTypes.FOOD);
            if (foodComp == null) continue;
            if ((avoidPoisonFoodSetting.isEnabled() || getSetting("IgnorePoison") != null && getSetting("IgnorePoison").isEnabled())
                    && !foodComp.effects().isEmpty()) continue;
            if (avoidRawFoodSetting.isEnabled() && isRawFood(st.getItem())) continue;
            int nutrition = foodComp.nutrition();
            int score = nutrition;
            if (preferGapples && (st.isOf(Items.GOLDEN_APPLE) || st.isOf(Items.ENCHANTED_GOLDEN_APPLE))) {
                score += 100;
            }
            if (score > bestNutrition) {
                bestNutrition = score;
                bestSlot = i;
            }
        }
        return bestSlot;
    }
}
