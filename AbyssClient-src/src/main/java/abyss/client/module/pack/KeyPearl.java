package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class KeyPearl extends Module {
    private final Setting centerSnapSetting = addAndReturn(Setting.bool("CenterSnap", false));
    private final Setting returnSlotSetting = addAndReturn(Setting.bool("ReturnSlot", true));
    private final Setting throwInAirSetting = addAndReturn(Setting.bool("ThrowInAir", true));
    private final Setting throwUnderfootSetting = addAndReturn(Setting.bool("ThrowUnderfoot", false));
    private final Setting pearlCooldownMsSetting = addAndReturn(Setting.number("PearlCooldownMs", 80, 0, 1000, 20));

    private long lastThrowTime = 0L;

    public KeyPearl() {
        super("KeyPearl", "Throws an Ender Pearl immediately when TAB (or assigned key) is pressed", Category.SURVIVAL);
        setVietnamese("Ném ngọc nhanh", "Nhấn TAB để ném Ender Pearl ngay lập tức rồi trả lại slot cũ");
        setKey(GLFW.GLFW_KEY_TAB);
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    protected void onEnable() {
        throwPearlNow();
        super.setEnabled(false);
    }

    @Override
    public void setEnabled(boolean enabled) {
        if (enabled) {
            throwPearlNow();
        }
        super.setEnabled(false);
    }

    public void throwPearlNow() {
        if (mc == null || mc.player == null || mc.world == null || mc.interactionManager == null) return;
        long now = System.currentTimeMillis();
        if (now - lastThrowTime < pearlCooldownMsSetting.getValue()) return;

        int prevSlot = mc.player.getInventory().getSelectedSlot();
        int pearlHotbar = -1;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ENDER_PEARL)) {
                pearlHotbar = i;
                break;
            }
        }

        if (pearlHotbar == -1) {
            for (int i = 9; i < 36; i++) {
                if (mc.player.getInventory().getStack(i).isOf(Items.ENDER_PEARL)) {
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, prevSlot, SlotActionType.SWAP, mc.player);
                    pearlHotbar = prevSlot;
                    break;
                }
            }
        }

        if (pearlHotbar == -1) return;

        float prevPitch = mc.player.getPitch();
        if (throwUnderfootSetting.isEnabled()) {
            mc.player.setPitch(88.0f);
        }

        mc.player.getInventory().getSelectedSlot() = pearlHotbar;
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.swingHand(Hand.MAIN_HAND);
        lastThrowTime = now;

        if (throwUnderfootSetting.isEnabled()) {
            mc.player.setPitch(prevPitch);
        }
        if (returnSlotSetting.isEnabled()) {
            mc.player.getInventory().getSelectedSlot() = prevSlot;
        }
    }
}
