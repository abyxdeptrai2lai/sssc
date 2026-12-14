package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;

public class Velocity extends Module {
    private static volatile Velocity INSTANCE;
    public boolean cancel = true;

    public Velocity() {
        super("Velocity", "Cancels incoming entity velocity packets on player", Category.PVP);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    @Override
    public void onTick() {
    }
}
