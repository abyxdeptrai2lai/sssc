package abyss.client.modules.impl;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class HoleESP extends Module {
    private static volatile HoleESP INSTANCE;

    public HoleESP() {
        super("HoleESP", "Renders box around obsidian/bedrock holes", Category.ESP);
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
