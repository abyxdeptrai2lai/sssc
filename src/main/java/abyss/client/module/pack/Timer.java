package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;
import net.minecraft.client.MinecraftClient;

public class Timer extends Module {
    private static float smoothedMultiplier = 1.0f;
    private final Setting tickMultiplier = addAndReturn(Setting.number("TickMultiplier", 100, 50, 200, 10));
    private final Setting safeCap = addAndReturn(Setting.bool("SafeCap", true));
    private final Setting tickMode = addAndReturn(Setting.mode("TickMode", java.util.List.of("Multiply", "Pulse"), 0));
    private final Setting smoothSync = addAndReturn(Setting.bool("SmoothSync", true));
    private final Setting speedPct = addAndReturn(Setting.number("SpeedPct", 100, 10, 300, 5));
    private final Setting pauseInMenu = addAndReturn(Setting.bool("PauseInMenu", true));
    private final Setting resetOnDisable = addAndReturn(Setting.bool("ResetOnDisable", true));
    private final Setting limitHighTimer = addAndReturn(Setting.bool("LimitHighTimer", true));
    private final Setting timerSpeedPct = addAndReturn(Setting.number("TimerSpeedPct", 100, 20, 250, 5));
    private final Setting timerPulseTicks = addAndReturn(Setting.number("TimerPulseTicks", 10, 1, 40, 1));

    public Timer() {
        super("Timer", "Timer (EXPLOIT)", Category.EXPLOIT);
        setVietnamese("Tăng/giảm nhịp Tick", "Tùy chỉnh nhịp Timer");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    private static Timer activeTimer() {
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module instanceof Timer timer && timer.isEnabled()) return timer;
        }
        return null;
    }

    public static boolean isActive() {
        return activeTimer() != null;
    }

    public static float getMultiplier() {
        Timer timer = activeTimer();
        if (timer == null) return 1.0f;

        MinecraftClient client = MinecraftClient.getInstance();
        if (timer.pauseInMenu.isEnabled() && client != null && client.currentScreen != null) return 1.0f;

        int percent = timer.tickMultiplier.getValue();
        if (timer.timerSpeedPct.getValue() != 100) percent = timer.timerSpeedPct.getValue();
        else if (timer.speedPct.getValue() != 100) percent = timer.speedPct.getValue();
        if (timer.limitHighTimer.isEnabled() || timer.safeCap.isEnabled()) {
            percent = Math.max(50, Math.min(200, percent));
        }
        float target = Math.max(0.2f, Math.min(3.0f, percent / 100.0f));
        if ("Pulse".equalsIgnoreCase(timer.tickMode.getMode()) && client != null && client.player != null) {
            int pulseTicks = Math.max(1, timer.timerPulseTicks.getValue());
            if (client.player.age % pulseTicks != 0) target = 1.0f;
        }
        if (timer.smoothSync.isEnabled()) {
            smoothedMultiplier += (target - smoothedMultiplier) * 0.20f;
            return smoothedMultiplier;
        }
        smoothedMultiplier = target;
        return target;
    }

    @Override
    public void onTick() {
        // Timer is applied by MinecraftClientMixin while the module is enabled.
    }
}
