package abyss.client.util;

import abyss.client.module.Module;
import abyss.client.modules.impl.Xray;
import abyss.client.ui.Setting;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Persists module setting values without changing module enable states. */
public final class ModuleSettingsStore {
    private static final Properties VALUES = new Properties();
    private static boolean loaded;

    private ModuleSettingsStore() {
    }

    private static synchronized void ensureLoaded() {
        if (loaded) return;
        loaded = true;

        Path file = getFile();
        if (!Files.isRegularFile(file)) return;

        try (InputStream input = Files.newInputStream(file)) {
            VALUES.load(input);
        } catch (IOException ignored) {
            // Keep defaults if the config file cannot be read.
        }
    }

    private static Path getFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("abyssclient-settings.properties");
    }

    public static synchronized void load(Module module) {
        if (module == null) return;
        ensureLoaded();

        String prefix = module.getClass().getName() + ".";
        for (Setting setting : module.getSettings()) {
            String value = VALUES.getProperty(prefix + setting.getName());
            if (value == null) continue;

            try {
                switch (setting.getType()) {
                    case BOOLEAN -> setting.setBool(Boolean.parseBoolean(value));
                    case MODE -> setting.setModeIndex(Integer.parseInt(value));
                    case NUMBER -> setting.setValue(Integer.parseInt(value));
                }
            } catch (NumberFormatException ignored) {
                // Ignore a malformed value and retain this setting's default.
            }
        }

        if (module instanceof Xray xray) {
            xray.coalOre = getBoolean(prefix + "coalOre", xray.coalOre);
            xray.ironOre = getBoolean(prefix + "ironOre", xray.ironOre);
            xray.goldOre = getBoolean(prefix + "goldOre", xray.goldOre);
            xray.diamondOre = getBoolean(prefix + "diamondOre", xray.diamondOre);
            xray.emeraldOre = getBoolean(prefix + "emeraldOre", xray.emeraldOre);
            xray.lapisOre = getBoolean(prefix + "lapisOre", xray.lapisOre);
            xray.redstoneOre = getBoolean(prefix + "redstoneOre", xray.redstoneOre);
            xray.copperOre = getBoolean(prefix + "copperOre", xray.copperOre);
            xray.quartzAndDebris = getBoolean(prefix + "quartzAndDebris", xray.quartzAndDebris);
            xray.chests = getBoolean(prefix + "chests", xray.chests);
            xray.spawners = getBoolean(prefix + "spawners", xray.spawners);
        }
    }

    private static boolean getBoolean(String key, boolean fallback) {
        String value = VALUES.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value);
    }

    public static synchronized void save(Module module) {
        if (module == null) return;
        ensureLoaded();

        String prefix = module.getClass().getName() + ".";
        for (Setting setting : module.getSettings()) {
            String value = switch (setting.getType()) {
                case BOOLEAN -> Boolean.toString(setting.isEnabled());
                case MODE -> Integer.toString(setting.getModeIndex());
                case NUMBER -> Integer.toString(setting.getValue());
            };
            VALUES.setProperty(prefix + setting.getName(), value);
        }

        if (module instanceof Xray xray) {
            VALUES.setProperty(prefix + "coalOre", Boolean.toString(xray.coalOre));
            VALUES.setProperty(prefix + "ironOre", Boolean.toString(xray.ironOre));
            VALUES.setProperty(prefix + "goldOre", Boolean.toString(xray.goldOre));
            VALUES.setProperty(prefix + "diamondOre", Boolean.toString(xray.diamondOre));
            VALUES.setProperty(prefix + "emeraldOre", Boolean.toString(xray.emeraldOre));
            VALUES.setProperty(prefix + "lapisOre", Boolean.toString(xray.lapisOre));
            VALUES.setProperty(prefix + "redstoneOre", Boolean.toString(xray.redstoneOre));
            VALUES.setProperty(prefix + "copperOre", Boolean.toString(xray.copperOre));
            VALUES.setProperty(prefix + "quartzAndDebris", Boolean.toString(xray.quartzAndDebris));
            VALUES.setProperty(prefix + "chests", Boolean.toString(xray.chests));
            VALUES.setProperty(prefix + "spawners", Boolean.toString(xray.spawners));
        }

        Path file = getFile();
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream output = Files.newOutputStream(file)) {
                VALUES.store(output, "Abyss Client module settings");
            }
        } catch (IOException ignored) {
            // Current-session values remain active even when disk saving fails.
        }
    }
}
