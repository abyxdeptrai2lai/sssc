package abyss.client.util;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;

public class SkinHelper {
    public static final String DEFAULT_SKIN_NAME = "";
    private static final AtomicBoolean FETCH_STARTED = new AtomicBoolean(false);
    private static volatile String resolvedSkinUrl = "";

    public static void initDefaultSkin() {
        if (!FETCH_STARTED.compareAndSet(false, true)) return;
        Thread t = new Thread(() -> {
            try {
                Path cacheDir = MinecraftClient.getInstance().runDirectory.toPath().resolve("config/abyssclient/skins");
                Files.createDirectories(cacheDir);
                Path cacheFile = cacheDir.resolve(DEFAULT_SKIN_NAME + ".json");

                String json = "";
                if (Files.exists(cacheFile)) {
                    json = Files.readString(cacheFile, StandardCharsets.UTF_8);
                }

                if (json.isBlank()) {
                    String profJson = httpGet("https://api.mojang.com/users/profiles/minecraft/" + DEFAULT_SKIN_NAME);
                    Matcher idMatcher = Pattern.compile("\"id\"\s*:\s*\"([0-9a-fA-F]+)\"").matcher(profJson);
                    if (idMatcher.find()) {
                        String uuid = idMatcher.group(1);
                        json = httpGet("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid);
                        if (!json.isBlank()) {
                            Files.writeString(cacheFile, json, StandardCharsets.UTF_8);
                        }
                    }
                }

                Matcher valMatcher = Pattern.compile("\"value\"\s*:\s*\"([^\"]+)\"").matcher(json);
                if (valMatcher.find()) {
                    String decoded = new String(Base64.getDecoder().decode(valMatcher.group(1)), StandardCharsets.UTF_8);
                    Matcher urlMatcher = Pattern.compile("\"url\"\s*:\s*\"(https?://[^\"]+)\"").matcher(decoded);
                    if (urlMatcher.find()) {
                        resolvedSkinUrl = urlMatcher.group(1);
                    }
                }
            } catch (Exception ignored) {}
        }, "");
        t.setDaemon(true);
        t.start();
    }

    public static String getResolvedSkinUrl() {
        return resolvedSkinUrl;
    }

    private static String httpGet(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);
            conn.setRequestProperty("User-Agent", "AbyssClient/1.21.1");
            if (conn.getResponseCode() != 200) return "";
            try (InputStream in = conn.getInputStream()) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            return "";
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public static String getCurrentSkinName() {
        return "";
    }

}
