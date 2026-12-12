package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class ArmorHUD extends Module {
    private static volatile ArmorHUD INSTANCE;

    public ArmorHUD() {
        super("ArmorHUD", "Renders armor HUD", Category.ESP);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null) return;
    }
}
