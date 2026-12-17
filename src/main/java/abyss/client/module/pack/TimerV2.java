package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.mixin.MinecraftClientAccessor;
import abyss.client.mixin.RenderTickCounterAccessor;
import abyss.client.ui.Setting;
import net.minecraft.client.render.RenderTickCounter;

public final class TimerV2 extends Module {
    private final Setting multiplier = addAndReturn(Setting.number("Multiplier", 1.5, 0.5, 2.0, 0.1));

    public TimerV2() {
        super("Timer V2", "Changes the local client tick rate", Category.MISC);
        setVietnamese("Timer V2", "Điều chỉnh tốc độ tick phía máy khách");
    }

    private Setting addAndReturn(Setting setting) { addSetting(setting); return setting; }

    private void apply(float ticksPerSecond) {
        if (mc == null) return;
        RenderTickCounter.Dynamic counter = ((MinecraftClientAccessor) mc).abyss$getRenderTickCounter();
        ((RenderTickCounterAccessor) counter).abyss$setTickTime(1000.0f / ticksPerSecond);
    }

    @Override
    public void onTick() {
        if (isEnabled()) apply((float) (20.0 * multiplier.getDoubleValue()));
    }

    @Override
    protected void onDisable() {
        apply(20.0f);
    }
}
