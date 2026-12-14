package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;

public class FastPlace extends Module {
    private static volatile FastPlace INSTANCE;

    public FastPlace() {
        super("FastPlace", "Removes item use cooldown via Mixin", Category.SURVIVAL);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    @Override
    public void onTick() {
    }
}
