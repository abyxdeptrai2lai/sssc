package abyss.client;

import abyss.client.module.ModuleManager;
import abyss.client.ui.ClickGUI;
import abyss.client.util.ClientConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class AbyssClient implements ClientModInitializer {
    private static final KeyBinding OPEN_GUI = KeyBindingHelper.registerKeyBinding(
        new KeyBinding(
            "key.abyssclient.clickgui",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_P,
            KeyBinding.Category.MISC
        )
    );

    @Override
    public void onInitializeClient() {
        ModuleManager.getInstance();
        ClientConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GUI.wasPressed()) {
                if (client.player != null && client.world != null && client.currentScreen == null) {
                    ClickGUI.markOpenedNow();
                    client.setScreen(new ClickGUI());
                }
            }
        });
    }
}