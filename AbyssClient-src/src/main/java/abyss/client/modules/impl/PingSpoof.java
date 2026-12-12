package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;

public class PingSpoof extends Module {
    private static volatile PingSpoof INSTANCE;
    public int delay = 1000;

    public PingSpoof() {
        super("PingSpoof", "Delays keep alive packets to spoof higher ping", Category.PVP);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    public static int getDelayMs() {
        return INSTANCE != null ? Math.max(0, INSTANCE.delay) : 1000;
    }

    @Override
    public void onTick() {
    }
}
