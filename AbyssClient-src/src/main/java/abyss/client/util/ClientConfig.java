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
    private static final int CONFIG_VERSION = 2;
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
            int version = parseInt(p.getProperty("config.version"), 0);
            if (version < CONFIG_VERSION) {
                // Older configs could carry an accidental Reach=true state.
                // Reset it once during migration, then preserve the user's future choice.
                p.setProperty("module.Reach.enabled", "false");
                p.setProperty("config.version", Integer.toString(CONFIG_VERSION));
                apply(p);
                save();
            } else {
                apply(p);
            }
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
                        case NUMBER -> s.setValue(Integer.parseInt(raw));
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

    private static Properties snapshot() {
        Properties p = new Properties();
        p.setProperty("config.version", Integer.toString(CONFIG_VERSION));
        for (Module m : ModuleManager.getInstance().getModules()) {
            if (m == null) continue;
            String prefix = "module." + m.getName() + ".";
            p.setProperty(prefix + "key", Integer.toString(m.getKey()));
            p.setProperty(prefix + "enabled", Boolean.toString(m.isEnabled()));
            for (Setting s : m.getSettings()) {
                String value = switch (s.getType()) {
                    case BOOLEAN -> Boolean.toString(s.isEnabled());
                    case MODE -> Integer.toString(s.getModeIndex());
                    case NUMBER -> Integer.toString(s.getValue());
                };
                p.setProperty(prefix + "setting." + s.getName(), value);
            }
        }
        return p;
    }

    public static boolean exportConfig() {
        try {
            Files.createDirectories(EXPORT_FILE.getParent());
            try (OutputStream out = Files.newOutputStream(EXPORT_FILE)) {
                snapshot().store(out, "Abyss Client exported settings");
            }
            return true;
        } catch (IOException | RuntimeException ignored) {
            return false;
        }
    }

    public static void save() {
        if (!loaded) return;
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                snapshot().store(out, "Abyss Client settings");
            }
        } catch (IOException | RuntimeException ignored) {}
    }

    private static int parseInt(String value, int fallback) {
        try { return Integer.parseInt(value); }
        catch (RuntimeException ignored) { return fallback; }
    }
}
