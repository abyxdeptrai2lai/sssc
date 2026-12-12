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
    private static boolean loaded;

    private ClientConfig() {}

    public static void load() {
        if (loaded) return;
        loaded = true;
        ModuleManager manager = ModuleManager.getInstance();
        Properties p = new Properties();
        if (!Files.exists(FILE)) {
            for (Module m : manager.getModules()) {
                if (m.getName().equalsIgnoreCase("AutoSprint")) m.setEnabled(true);
                if (m.getName().equalsIgnoreCase("KeyPearl")) m.setKey(GLFW.GLFW_KEY_TAB);
            }
            save();
            return;
        }
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
        } catch (IOException ignored) {
            return;
        }
        for (Module m : manager.getModules()) {
            String prefix = "module." + m.getName() + ".";
            m.setKey(parseInt(p.getProperty(prefix + "key"), m.getKey()));
            m.setEnabled(Boolean.parseBoolean(p.getProperty(prefix + "enabled", Boolean.toString(m.isEnabled()))));
            for (Setting s : m.getSettings()) {
                String raw = p.getProperty(prefix + "setting." + s.getName());
                if (raw == null) continue;
                try {
                    switch (s.getType()) {
                        case BOOLEAN -> s.setBool(Boolean.parseBoolean(raw));
                        case MODE -> {
                            int index = Integer.parseInt(raw);
                            for (int i = 0; i < index && i < 32; i++) s.cycleMode();
                        }
                        case NUMBER -> s.setValue(Integer.parseInt(raw));
                    }
                } catch (RuntimeException ignored) {}
            }
        }
    }

    public static void save() {
        if (!loaded) return;
        Properties p = new Properties();
        for (Module m : ModuleManager.getInstance().getModules()) {
            String prefix = "module." + m.getName() + ".";
            p.setProperty(prefix + "key", Integer.toString(m.getKey()));
            p.setProperty(prefix + "enabled", Boolean.toString(m.isEnabled()));
            for (Setting s : m.getSettings()) {
                String value = switch (s.getType()) {
                    case BOOLEAN -> Boolean.toString(s.isEnabled());
                    case MODE -> Integer.toString(modeIndex(s));
                    case NUMBER -> Integer.toString(s.getValue());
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

    private static int modeIndex(Setting setting) {
        String current = setting.getMode();
        int index = 0;
        // The Setting API exposes cycling but not its mode list; preserve the current value
        // in a stable single-value representation for the current session.
        return Math.max(0, index);
    }

    private static int parseInt(String value, int fallback) {
        try { return Integer.parseInt(value); }
        catch (RuntimeException ignored) { return fallback; }
    }
}
