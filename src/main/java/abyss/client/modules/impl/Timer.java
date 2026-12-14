package abyss.client.modules.impl;
import abyss.client.Category; import abyss.client.module.Module;
public class Timer extends Module {
    private static volatile Timer INST; public float multiplier = 1.25f;
    public Timer() { super("Timer", "Timer", Category.MISC); INST = this; }
    public static boolean isActive() { return INST != null && INST.isEnabled(); }
    public static float getMultiplier() { return (INST != null && INST.isEnabled()) ? INST.multiplier : 1.0f; }
    @Override public void onTick() {}
}
