package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public class AutoSprint extends Module {
    public AutoSprint() {
        super("AutoSprint", "AutoSprint (MOVEMENT)", Category.MISC);
        setVietnamese("Tự động chạy", "Tự động bật chạy khi giữ phím tiến và đủ điều kiện chạy.");
    }

    public static boolean shouldSprint(ClientPlayerEntity player) {
        if (player == null) return false;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player != player || client.world == null || client.options == null) return false;

        boolean enabled = false;
        for (Module module : abyss.client.module.ModuleManager.getInstance().getModules()) {
            if (module instanceof AutoSprint autoSprint && autoSprint.isEnabled()) {
                enabled = true;
                break;
            }
        }
        if (!enabled) return false;

        return client.options.forwardKey.isPressed()
            && !client.options.sneakKey.isPressed()
            && !player.isSneaking()
            && !player.horizontalCollision
            && player.getHungerManager().getFoodLevel() > 6;
    }
}
