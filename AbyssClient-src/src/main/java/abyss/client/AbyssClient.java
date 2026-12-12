package abyss.client;

import abyss.client.module.ModuleManager;
import abyss.client.util.ClientConfig;
import abyss.client.util.DiscordRPCManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;

public class AbyssClient implements ModInitializer, ClientModInitializer {
    @Override
    public void onInitialize() {
        ModuleManager.getInstance();
    }

    @Override
    public void onInitializeClient() {
        DiscordRPCManager.start();
        abyss.client.render.XrayWorldRenderer.register();
        abyss.client.util.SkinHelper.initDefaultSkin();
        ModuleManager.getInstance();
        ClientConfig.load();
    }
}
