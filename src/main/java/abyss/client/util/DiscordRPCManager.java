package abyss.client.util;

import net.arikia.dev.drpc.DiscordEventHandlers;
import net.arikia.dev.drpc.DiscordRPC;
import net.arikia.dev.drpc.DiscordRichPresence;

public class DiscordRPCManager {
    private static boolean started = false;
    private static final String CLIENT_ID = "123456789012345678"; // THAY BẰNG CLIENT ID CỦA MÀY

    public static void start() {
        if (started) return;
        started = true;

        try {
            DiscordEventHandlers handlers = new DiscordEventHandlers.Builder().build();
            DiscordRPC.discordInitialize(CLIENT_ID, handlers, true);

            DiscordRichPresence presence = new DiscordRichPresence.Builder("TOI MUON LAM VUA MC")
                    .setDetails("Abyss Client")
                    .setDetails("1.21.1")
                    .setBigImage("abyss_logo", "Abyss Client")
                    .build();

            DiscordRPC.discordUpdatePresence(presence);
        } catch (Exception e) {
            System.err.println("Discord RPC failed to start: " + e.getMessage());
        }
    }

    public static void stop() {
        if (!started) return;
        started = false;
        try {
            DiscordRPC.discordShutdown();
        } catch (Exception ignored) {}
    }
}
