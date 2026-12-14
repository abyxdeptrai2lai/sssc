package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.LingeringPotionItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class AutoBuff extends Module {
    private final Setting speedBuffSetting = addAndReturn(Setting.bool("SpeedPotion", true));
    private final Setting strengthBuffSetting = addAndReturn(Setting.bool("StrengthPotion", true));
    private final Setting fireResBuffSetting = addAndReturn(Setting.bool("FireResistance", true));
    private final Setting healBuffSetting = addAndReturn(Setting.bool("HealingPotion", true));
    private final Setting regenBuffSetting = addAndReturn(Setting.bool("RegenerationPotion", true));
    private final Setting returnSlotSetting = addAndReturn(Setting.bool("ReturnSlot", true));
    private final Setting refreshTicksSetting = addAndReturn(Setting.number("RefreshTicks", 40, 10, 160, 10));

    private int cooldown = 0;
    private int restoreSlot = -1;

    public AutoBuff() {
        super("AutoBuff", "Automatically drinks or throws beneficial potions when missing or expiring", Category.SURVIVAL);
        setVietnamese("Tự buff thuốc", "Tự động dùng thuốc Tốc độ, Sức mạnh, Kháng lửa, Hồi máu khi cần");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (mc.player.isUsingItem() && mc.player.getActiveItem().getItem() instanceof PotionItem) return;
        if (restoreSlot >= 0 && !mc.player.isUsingItem()) {
            if (returnSlotSetting.isEnabled() && restoreSlot < 9) {
                mc.player.getInventory().selectedSlot = restoreSlot;
            }
            restoreSlot = -1;
            if (mc.options != null) mc.options.useKey.setPressed(false);
        }

        RegistryEntry<StatusEffect> neededEffect = findNeededEffect();
        if (neededEffect == null) return;

        int hotbarSlot = findPotionSlotInHotbar(neededEffect);
        if (hotbarSlot == -1) {
            int invSlot = findPotionSlotInInventory(neededEffect);
            if (invSlot != -1) {
                int targetHotbar = findBestHotbarSlotForMove();
                moveInvToHotbar(invSlot, targetHotbar);
                cooldown = 4;
                return;
            }
        }

        if (hotbarSlot == -1) return;

        ItemStack stack = mc.player.getInventory().getStack(hotbarSlot);
        if (stack.isEmpty()) return;

        int prevSlot = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = hotbarSlot;

        if (stack.getItem() instanceof SplashPotionItem || stack.getItem() instanceof LingeringPotionItem) {
            float prevPitch = mc.player.getPitch();
            mc.player.setPitch(88.0f);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.setPitch(prevPitch);
            if (returnSlotSetting.isEnabled()) mc.player.getInventory().selectedSlot = prevSlot;
            cooldown = 8;
        } else if (stack.getItem() instanceof PotionItem) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            if (mc.options != null) mc.options.useKey.setPressed(true);
            restoreSlot = prevSlot;
            cooldown = 32;
        }

        if ((stack.getItem() instanceof SplashPotionItem || stack.getItem() instanceof LingeringPotionItem)
                && returnSlotSetting.isEnabled() && prevSlot >= 0 && prevSlot < 9) {
            mc.player.getInventory().selectedSlot = prevSlot;
        }
    }

    @Override
    protected void onDisable() {
        if (mc != null && mc.options != null) mc.options.useKey.setPressed(false);
        if (mc != null && mc.player != null && restoreSlot >= 0 && restoreSlot < 9) {
            mc.player.getInventory().selectedSlot = restoreSlot;
        }
        restoreSlot = -1;
        cooldown = 0;
    }

    private RegistryEntry<StatusEffect> findNeededEffect() {
        if (mc == null || mc.player == null) return null;
        int minTicks = refreshTicksSetting.getValue();

        if (healBuffSetting.isEnabled() && mc.player.getHealth() <= 12.0f && hasMatchingPotionAnywhere(StatusEffects.INSTANT_HEALTH)) {
            return StatusEffects.INSTANT_HEALTH;
        }
        if (regenBuffSetting.isEnabled() && shouldBuff(StatusEffects.REGENERATION, minTicks) && hasMatchingPotionAnywhere(StatusEffects.REGENERATION)) {
            return StatusEffects.REGENERATION;
        }
        if (strengthBuffSetting.isEnabled() && shouldBuff(StatusEffects.STRENGTH, minTicks) && hasMatchingPotionAnywhere(StatusEffects.STRENGTH)) {
            return StatusEffects.STRENGTH;
        }
        if (speedBuffSetting.isEnabled() && shouldBuff(StatusEffects.SPEED, minTicks) && hasMatchingPotionAnywhere(StatusEffects.SPEED)) {
            return StatusEffects.SPEED;
        }
        if (fireResBuffSetting.isEnabled() && shouldBuff(StatusEffects.FIRE_RESISTANCE, minTicks) && hasMatchingPotionAnywhere(StatusEffects.FIRE_RESISTANCE)) {
            return StatusEffects.FIRE_RESISTANCE;
        }
        return null;
    }

    private boolean shouldBuff(RegistryEntry<StatusEffect> effect, int minTicks) {
        if (mc == null || mc.player == null) return false;
        StatusEffectInstance inst = mc.player.getStatusEffect(effect);
        return inst == null || inst.getDuration() <= minTicks;
    }

    private boolean hasMatchingPotionAnywhere(RegistryEntry<StatusEffect> effect) {
        return findPotionSlotInHotbar(effect) != -1 || findPotionSlotInInventory(effect) != -1;
    }

    private int findPotionSlotInHotbar(RegistryEntry<StatusEffect> effect) {
        if (mc == null || mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            if (stackHasEffect(mc.player.getInventory().getStack(i), effect)) return i;
        }
        return -1;
    }

    private int findPotionSlotInInventory(RegistryEntry<StatusEffect> effect) {
        if (mc == null || mc.player == null) return -1;
        for (int i = 9; i < 36; i++) {
            if (stackHasEffect(mc.player.getInventory().getStack(i), effect)) return i;
        }
        return -1;
    }

    private boolean stackHasEffect(ItemStack stack, RegistryEntry<StatusEffect> targetEffect) {
        if (stack == null || stack.isEmpty()) return false;
        if (!(stack.getItem() instanceof PotionItem || stack.getItem() instanceof SplashPotionItem || stack.getItem() instanceof LingeringPotionItem)) {
            return false;
        }
        PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
        if (contents == null) return false;
        for (StatusEffectInstance eff : contents.getEffects()) {
            if (eff.getEffectType().equals(targetEffect)) {
                return true;
            }
        }
        return false;
    }

    private int findBestHotbarSlotForMove() {
        if (mc == null || mc.player == null) return 8;
        for (int i = 8; i >= 0; i--) {
            if (mc.player.getInventory().getStack(i).isEmpty()) return i;
        }
        return 8;
    }

    private void moveInvToHotbar(int invSlot, int hotbarSlot) {
        if (mc == null || mc.player == null || mc.interactionManager == null) return;
        int syncId = mc.player.currentScreenHandler.syncId;
        mc.interactionManager.clickSlot(syncId, invSlot, hotbarSlot, SlotActionType.SWAP, mc.player);
    }
}
