package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import abyss.client.mixin.LivingEntityAccessor;

/** Reduces the vanilla jump cooldown on the local player. */
public final class NoJumpDelayV2 extends Module {
    private final Setting delay = Setting.number("Delay", 1, 0, 4, 1);

    public NoJumpDelayV2() {
        super("NoJumpDelay V2", "Adjusts the local jump cooldown.", Category.MISC);
        addSetting(delay);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        LivingEntityAccessor accessor = (LivingEntityAccessor) mc.player;
        int current = accessor.abyss$getJumpingCooldown();
        int configured = delay.getValue();
        if (current > configured) accessor.abyss$setJumpingCooldown(configured);
    }
}
