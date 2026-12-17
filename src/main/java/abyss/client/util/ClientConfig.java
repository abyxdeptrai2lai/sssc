package abyss.client.util;

import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

public final class ClientConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("abyssclient.properties");
    private static final Path EXPORT_FILE = FabricLoader.getInstance().getConfigDir().resolve("abyssclient-export.properties");
    private static boolean loaded;

    private ClientConfig() {}

    public static Path getExportFile() { return EXPORT_FILE; }

    public static void load() {
        if (loaded) return;
        loaded = true;
        ModuleManager manager = ModuleManager.getInstance();
        if (!Files.exists(FILE)) {
            for (Module m : manager.getModules()) {
                if (m.getName().equalsIgnoreCase("AutoSprint")) m.setEnabled(true);
                if (m.getName().equalsIgnoreCase("KeyPearl")) m.setKey(GLFW.GLFW_KEY_TAB);
            }
            save();
            return;
        }
        try (InputStream in = Files.newInputStream(FILE)) {
            Properties p = new Properties();
            p.load(in);
            // Migrate older configs: clear a stale Reach=true value that may
            // have been saved by earlier builds, so Reach cannot activate
            // unexpectedly after updating.
            int configVersion = parseInt(p.getProperty("config.version"), 0);
            if (configVersion < 3) {
                p.setProperty("module.Reach.enabled", "false");
                p.setProperty("config.version", "3");
            }
            apply(p);
            if (configVersion < 3) save();
        } catch (IOException ignored) {}
    }

    private static void apply(Properties p) {
        for (Module m : ModuleManager.getInstance().getModules()) {
            String prefix = "module." + m.getName() + ".";
            m.setKey(parseInt(p.getProperty(prefix + "key"), m.getKey()));
            m.setEnabled(Boolean.parseBoolean(p.getProperty(prefix + "enabled", Boolean.toString(m.isEnabled()))));
            for (Setting s : m.getSettings()) {
                String raw = p.getProperty(prefix + "setting." + s.getName());
                if (raw == null) continue;
                try {
                    switch (s.getType()) {
                        case BOOLEAN -> s.setBool(Boolean.parseBoolean(raw));
                        case MODE -> s.setModeIndex(Integer.parseInt(raw));
                        case NUMBER -> s.setDoubleValue(Double.parseDouble(raw.replace(',', '.')));
                    }
                } catch (RuntimeException ignored) {}
            }
        }
    }

    public static boolean importFrom(Path source) {
        if (source == null || !Files.isRegularFile(source)) return false;
        String name = source.getFileName() == null ? "" : source.getFileName().toString().toLowerCase();
        if (!name.endsWith(".properties") && !name.endsWith(".cfg")) return false;
        try (InputStream in = Files.newInputStream(source)) {
            Properties p = new Properties();
            p.load(in);
            apply(p);
            loaded = true;
            save();
            return true;
        } catch (IOException | RuntimeException ignored) {
            return false;
        }
    }

    public static boolean exportConfig() {
        save();
        try {
            Files.createDirectories(EXPORT_FILE.getParent());
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(FILE)) { p.load(in); }
            try (OutputStream out = Files.newOutputStream(EXPORT_FILE)) {
                p.store(out, "Abyss Client exported settings");
            }
            return true;
        } catch (IOException ignored) {
            return false;
        }
    }

    public static void save() {
        if (!loaded) return;
        Properties p = new Properties();
        p.setProperty("config.version", "3");
        for (Module m : ModuleManager.getInstance().getModules()) {
            String prefix = "module." + m.getName() + ".";
            p.setProperty(prefix + "key", Integer.toString(m.getKey()));
            p.setProperty(prefix + "enabled", Boolean.toString(m.isEnabled()));
            for (Setting s : m.getSettings()) {
                String value = switch (s.getType()) {
                    case BOOLEAN -> Boolean.toString(s.isEnabled());
                    case MODE -> Integer.toString(s.getModeIndex());
                    case NUMBER -> Double.toString(s.getDoubleValue());
                };
                p.setProperty(prefix + "setting." + s.getName(), value);
            }
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "Abyss Client settings");
            }
        } catch (IOException ignored) {}
    }

    private static int parseInt(String value, int fallback) {
        try { return Integer.parseInt(value); }
        catch (RuntimeException ignored) { return fallback; }
    }
}
