package abyss.client;

import abyss.client.module.ModuleManager;
import abyss.client.util.ClientConfig;
import net.fabricmc.api.ClientModInitializer;

public final class AbyssClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager.getInstance();
        ClientConfig.load();
    }
}
