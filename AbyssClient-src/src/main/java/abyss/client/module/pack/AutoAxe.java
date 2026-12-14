package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class AutoAxe extends Module {
    private final Setting breakShield = addAndReturn(Setting.bool("BreakShield", true));
    private final Setting returnSlot = addAndReturn(Setting.bool("ReturnSlot", true));
    private final Setting onlyWhenShielding = addAndReturn(Setting.bool("OnlyWhenShielding", true));
    private final Setting switchBackAfterHit = addAndReturn(Setting.bool("SwitchBackAfterHit", true));

    private int previousSlot = -1;
    private int selectedSlot = -1;

    public AutoAxe() {
        super("AutoAxe", "Selects an axe when a player target is blocking", Category.PVP);
        setVietnamese("Tự chọn rìu", "Tự chọn rìu khi ngắm người chơi đang giơ khiên");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.options == null) return;
        PlayerEntity target = null;
        if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof PlayerEntity player
                && player != mc.player && player.isAlive()) target = player;

        boolean shouldSwitch = breakShield.isEnabled() && target != null
            && (!onlyWhenShielding.isEnabled() || target.isBlocking())
            && mc.options.attackKey.isPressed();

        if (!shouldSwitch) {
            if (switchBackAfterHit.isEnabled() || returnSlot.isEnabled()) restoreSlot();
            return;
        }

        int axeSlot = findAxe();
        if (axeSlot < 0 || axeSlot == mc.player.getInventory().selectedSlot) return;
        if (previousSlot < 0) previousSlot = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = axeSlot;
        selectedSlot = axeSlot;
    }

    private int findAxe() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) return i;
        }
        return -1;
    }

    private void restoreSlot() {
        if (previousSlot < 0 || mc == null || mc.player == null) return;
        if (mc.player.getInventory().selectedSlot == selectedSlot) {
            mc.player.getInventory().selectedSlot = previousSlot;
        }
        previousSlot = -1;
        selectedSlot = -1;
    }

    @Override
    protected void onDisable() {
        restoreSlot();
    }
}
