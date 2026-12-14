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
    private int previousSlot = -1;
    private boolean drinking = false;
    private boolean previousUsePressed;
    private boolean capturedUseKey;
    private int swappedInventorySlot = -1;
    private int swappedHotbarSlot = -1;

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
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null || mc.options == null) return;
        if (drinking) {
            if (mc.player.isUsingItem()) {
                mc.options.useKey.setPressed(true);
                return;
            }
            drinking = false;
            restoreUseKeyState();
            restorePreviousSlot();
            cooldown = 8;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }

        RegistryEntry<StatusEffect> neededEffect = findNeededEffect();
        if (neededEffect == null) return;

        int hotbarSlot = findPotionSlotInHotbar(neededEffect);
        if (hotbarSlot == -1) {
            int invSlot = findPotionSlotInInventory(neededEffect);
            if (invSlot != -1) {
                int targetHotbar = findBestHotbarSlotForMove();
                if (targetHotbar < 0 || mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
                moveInvToHotbar(invSlot, targetHotbar);
                hotbarSlot = targetHotbar;
            }
        }

        if (hotbarSlot == -1) return;

        ItemStack stack = mc.player.getInventory().getStack(hotbarSlot);
        if (stack.isEmpty()) return;

        if (previousSlot < 0) previousSlot = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = hotbarSlot;

        if (stack.getItem() instanceof SplashPotionItem || stack.getItem() instanceof LingeringPotionItem) {
            float prevPitch = mc.player.getPitch();
            mc.player.setPitch(88.0f);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.setPitch(prevPitch);
            cooldown = 8;
            restorePreviousSlot();
        } else if (stack.getItem() instanceof PotionItem) {
            previousUsePressed = mc.options.useKey.isPressed();
            capturedUseKey = true;
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.options.useKey.setPressed(true);
            drinking = true;
        }

        if (!returnSlotSetting.isEnabled()) previousSlot = -1;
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
        if (mc == null || mc.player == null) return -1;
        for (int i = 8; i >= 0; i--) {
            if (mc.player.getInventory().getStack(i).isEmpty()) return i;
        }
        return -1;
    }

    private void restoreUseKeyState() {
        if (capturedUseKey && mc != null && mc.options != null) {
            mc.options.useKey.setPressed(previousUsePressed);
        }
        capturedUseKey = false;
    }

    private void restorePreviousSlot() {
        if (mc != null && mc.player != null && mc.interactionManager != null
                && swappedInventorySlot >= 9 && swappedInventorySlot < 36
                && swappedHotbarSlot >= 0 && swappedHotbarSlot < 9
                && mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                swappedInventorySlot, swappedHotbarSlot, SlotActionType.SWAP, mc.player);
        }
        swappedInventorySlot = -1;
        swappedHotbarSlot = -1;

        if (returnSlotSetting.isEnabled() && previousSlot >= 0 && previousSlot < 9 && mc != null && mc.player != null) {
            mc.player.getInventory().selectedSlot = previousSlot;
        }
        previousSlot = -1;
    }

    @Override
    protected void onDisable() {
        drinking = false;
        restoreUseKeyState();
        restorePreviousSlot();
    }

    private void moveInvToHotbar(int invSlot, int hotbarSlot) {
        if (mc == null || mc.player == null || mc.interactionManager == null) return;
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        int syncId = mc.player.playerScreenHandler.syncId;
        swappedInventorySlot = invSlot;
        swappedHotbarSlot = hotbarSlot;
        mc.interactionManager.clickSlot(syncId, invSlot, hotbarSlot, SlotActionType.SWAP, mc.player);
    }
}
