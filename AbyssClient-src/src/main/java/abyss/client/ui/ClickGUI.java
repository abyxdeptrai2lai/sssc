package abyss.client.ui;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.module.pack.FOVV2;
import abyss.client.util.ModuleSettingsStore;
import abyss.client.modules.impl.Xray;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ClickGUI extends Screen {
    // Tong mau hong canh sen (lotus pink)
    private static final int BG_PANEL = 0xE626111D;
    private static final int BG_HEADER = 0xFF9E1B5B;
    private static final int BORDER_LOTUS = 0xFFE03C8A;
    private static final int ROW_OFF = 0xB8331627;
    private static final int ROW_ON = 0xE0C92A76;
    private static final int ROW_HOVER = 0xF0E84A96;
    private static final int TEXT_ACTIVE = 0xFFFFFFFF;
    private static final int TEXT_ON = 0xFFFFE6F2;
    private static final int TEXT_OFF = 0xFFF2C6DC;
    private static final int TEXT_MUTED = 0xFFD994B6;

    private static final String[] KNOWN_MODULE_CLASSES = new String[]{
        "abyss.client.module.pack.AimAssist", "abyss.client.module.pack.AirPlace", "abyss.client.module.pack.AnchorAura", "abyss.client.module.pack.AntiAFK", "abyss.client.module.pack.AntiBlindness", "abyss.client.module.pack.AntiBot", "abyss.client.module.pack.AntiHunger", "abyss.client.module.pack.AntiKick", "abyss.client.module.pack.AntiKnockback", "abyss.client.module.pack.AntiVoid", "abyss.client.module.pack.ArmorHUD", "abyss.client.module.pack.ArrayListHUD", "abyss.client.module.pack.AutoAxe", "abyss.client.module.pack.AutoBow", "abyss.client.module.pack.AutoBuff", "abyss.client.module.pack.AutoClicker", "abyss.client.module.pack.AutoCrystal", "abyss.client.module.pack.AutoEXP", "abyss.client.module.pack.AutoEat", "abyss.client.module.pack.AutoGG", "abyss.client.module.pack.AutoHotbarRefill", "abyss.client.module.pack.AutoLog", "abyss.client.module.pack.AutoMine", "abyss.client.module.pack.AutoReconnect", "abyss.client.module.pack.AutoReplenish", "abyss.client.module.pack.AutoRespawn", "abyss.client.module.pack.AutoShield", "abyss.client.module.pack.AutoSprint", "abyss.client.module.pack.AutoStart", "abyss.client.module.pack.AutoSword", "abyss.client.module.pack.AutoTool", "abyss.client.module.pack.AutoTotem", "abyss.client.module.pack.AutoTrap", "abyss.client.module.pack.AutoWalk", "abyss.client.module.pack.BaseFinder", "abyss.client.module.pack.BedESP", "abyss.client.module.pack.BetterChat", "abyss.client.module.pack.Blink", "abyss.client.module.pack.BlockESP", "abyss.client.module.pack.BoatFly", "abyss.client.module.pack.BowSpam", "abyss.client.module.pack.Burrow", "abyss.client.module.pack.CameraClip", "abyss.client.module.pack.ChatCoords", "abyss.client.module.pack.ChestESP", "abyss.client.module.pack.ChestStealer", "abyss.client.module.pack.CriticalHits", "abyss.client.module.pack.CrystalAura", "abyss.client.module.pack.CrystalESP", "abyss.client.module.pack.DupeCheck", "abyss.client.module.pack.ElytraFly", "abyss.client.module.pack.FPSBoost", "abyss.client.module.pack.FastBow", "abyss.client.module.pack.FastBreak", "abyss.client.module.pack.FastPlace", "abyss.client.module.pack.Flight", "abyss.client.module.pack.Freecam", "abyss.client.module.pack.Fullbright", "abyss.client.module.pack.FOVV2", "abyss.client.module.pack.ViewModelV2", "abyss.client.module.pack.GhostHand", "abyss.client.module.pack.HealthTags", "abyss.client.module.pack.HitboxExpand", "abyss.client.module.pack.HoleESP", "abyss.client.module.pack.HoleFiller", "abyss.client.module.pack.InventoryCleaner", "abyss.client.module.pack.ItemESP", "abyss.client.module.pack.Jesus", "abyss.client.module.pack.KeyPearl", "abyss.client.module.pack.KillAura", "abyss.client.module.pack.LowFire", "abyss.client.module.pack.MiddleClickFriend", "abyss.client.module.pack.MobESP", "abyss.client.module.pack.Nametags", "abyss.client.module.pack.NoCrystalAnim", "abyss.client.module.pack.NoFall", "abyss.client.module.pack.NoJumpDelayV2", "abyss.client.module.pack.AntiCrashV2", "abyss.client.module.pack.NoOverlay", "abyss.client.module.pack.NoSlow", "abyss.client.module.pack.NoSwing", "abyss.client.module.pack.NoWeather", "abyss.client.module.pack.OffhandGap", "abyss.client.module.pack.PacketBypass", "abyss.client.module.pack.Parkour", "abyss.client.module.pack.PlayerESP", "abyss.client.module.pack.PortalGodMode", "abyss.client.module.pack.Reach", "abyss.client.module.pack.SafeWalk", "abyss.client.module.pack.Scaffold", "abyss.client.module.pack.SeedCracker", "abyss.client.module.pack.SelfTrap", "abyss.client.module.pack.ShulkerESP", "abyss.client.module.pack.SoundFilter", "abyss.client.module.pack.Spammer", "abyss.client.module.pack.SpawnerESP", "abyss.client.module.pack.Speed", "abyss.client.module.pack.Surround", "abyss.client.module.pack.TPSMeter", "abyss.client.module.pack.TargetHUD", "abyss.client.module.pack.TimeChanger", "abyss.client.module.pack.Timer", "abyss.client.module.pack.TotemPopCount", "abyss.client.module.pack.Tracers", "abyss.client.module.pack.TriggerBot", "abyss.client.module.pack.Velocity", "abyss.client.module.pack.Waypoints", "abyss.client.module.pack.Xray", "abyss.client.module.pack.Zoom", "abyss.client.modules.impl.AirPlace", "abyss.client.modules.impl.ArmorHUD", "abyss.client.modules.impl.AutoBuff", "abyss.client.modules.impl.AutoEXP", "abyss.client.modules.impl.AutoEat", "abyss.client.modules.impl.AutoHotbarRefill", "abyss.client.modules.impl.AutoLog", "abyss.client.modules.impl.AutoMine", "abyss.client.modules.impl.AutoRespawn", "abyss.client.modules.impl.AutoStart", "abyss.client.modules.impl.AutoTool", "abyss.client.modules.impl.AutoWalk", "abyss.client.modules.impl.BedESP", "abyss.client.modules.impl.BlockESP", "abyss.client.modules.impl.BoatFly", "abyss.client.modules.impl.CameraClip", "abyss.client.modules.impl.ChestESP", "abyss.client.modules.impl.ChestStealer", "abyss.client.modules.impl.CrystalESP", "abyss.client.modules.impl.ESP", "abyss.client.modules.impl.ElytraFly", "abyss.client.modules.impl.FastBreak", "abyss.client.modules.impl.FastPlace", "abyss.client.modules.impl.Freecam", "abyss.client.modules.impl.Fullbright", "abyss.client.modules.impl.HealthTags", "abyss.client.modules.impl.HoleESP", "abyss.client.modules.impl.ItemESP", "abyss.client.modules.impl.Jesus", "abyss.client.modules.impl.KeyPearl", "abyss.client.modules.impl.MobESP", "abyss.client.modules.impl.Nametags", "abyss.client.modules.impl.NoFall", "abyss.client.modules.impl.NoOverlay", "abyss.client.modules.impl.NoWeather", "abyss.client.modules.impl.Parkour", "abyss.client.modules.impl.PingSpoof", "abyss.client.modules.impl.PlayerESP", "abyss.client.modules.impl.SafeWalk", "abyss.client.modules.impl.Scaffold", "abyss.client.modules.impl.ShulkerESP", "abyss.client.modules.impl.SpawnerESP", "abyss.client.modules.impl.Speed", "abyss.client.modules.impl.TargetHUD", "abyss.client.modules.impl.TimeChanger", "abyss.client.modules.impl.Timer", "abyss.client.modules.impl.Tracers", "abyss.client.modules.impl.Velocity", "abyss.client.modules.impl.Xray", "abyss.client.modules.impl.Zoom"
    };

    private static volatile long lastOpenedMs = 0L;
    private static final Map<String, Integer> CUSTOM_KEYBINDS = new ConcurrentHashMap<>();
    private static final Map<String, Module> FALLBACK_INSTANCES = new LinkedHashMap<>();
    private static volatile boolean KEYBINDS_LOADED = false;

    private static synchronized void ensureKeybindsLoaded() {
        if (KEYBINDS_LOADED) return;
        KEYBINDS_LOADED = true;
        Path file = FabricLoader.getInstance().getConfigDir().resolve("abyssclient-keybinds.properties");
        if (!Files.isRegularFile(file)) return;

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
            for (String key : properties.stringPropertyNames()) {
                try {
                    int value = Integer.parseInt(properties.getProperty(key, "-1").trim());
                    if (value > 0) CUSTOM_KEYBINDS.put(key, value);
                } catch (NumberFormatException ignored) {
                    // Ignore malformed individual entries without losing valid bindings.
                }
            }
        } catch (IOException ignored) {
            // A missing or unreadable config must not prevent the client from opening.
        }
    }

    private static synchronized void saveKeybinds() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("abyssclient-keybinds.properties");
        Properties properties = new Properties();
        for (Map.Entry<String, Integer> entry : CUSTOM_KEYBINDS.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null && entry.getValue() > 0) {
                properties.setProperty(entry.getKey(), Integer.toString(entry.getValue()));
            }
        }

        try {
            Files.createDirectories(file.getParent());
            try (OutputStream output = Files.newOutputStream(file)) {
                properties.store(output, "Abyss Client module keybinds");
            }
        } catch (IOException ignored) {
            // Keep the in-memory binding even if disk persistence is unavailable.
        }
    }

    private final Map<Category, Integer> categoryScroll = new EnumMap<>(Category.class);
    private Module selectedModule = null;
    private Module hoveredModule = null;
    private Module bindingModule = null;
    private int settingScroll = 0;

    public static void markOpenedNow() {
        lastOpenedMs = System.currentTimeMillis();
    }

    public static long getLastOpenedMs() {
        return lastOpenedMs;
    }

    public static void setKeybindFor(String moduleName, int keyCode) {
        ensureKeybindsLoaded();
        if (moduleName == null || moduleName.isBlank()) return;
        if (keyCode <= 0) CUSTOM_KEYBINDS.remove(moduleName);
        else CUSTOM_KEYBINDS.put(moduleName, keyCode);
        saveKeybinds();
    }

    public static void setKeybindFor(Module module, int keyCode) {
        ensureKeybindsLoaded();
        if (module == null) return;
        String classKey = module.getClass().getName();
        if (keyCode <= 0) {
            CUSTOM_KEYBINDS.remove(classKey);
            CUSTOM_KEYBINDS.remove(module.getName());
        } else {
            CUSTOM_KEYBINDS.put(classKey, keyCode);
        }
        module.setKey(keyCode <= 0 ? -1 : keyCode);
        saveKeybinds();
    }

    public static int getKeybindFor(String moduleName) {
        ensureKeybindsLoaded();
        if (moduleName == null) return -1;
        Integer custom = CUSTOM_KEYBINDS.get(moduleName);
        if (custom != null) return custom;
        for (Module mod : collectAllModules()) {
            if (moduleName.equalsIgnoreCase(mod.getName())) {
                int key = mod.getKey();
                if (key > 0) return key;
            }
        }
        return -1;
    }

    public static int getKeybindFor(Module module) {
        ensureKeybindsLoaded();
        if (module == null) return -1;
        Integer custom = CUSTOM_KEYBINDS.get(module.getClass().getName());
        if (custom != null) return custom;
        if (module.getKey() > 0) return module.getKey();

        int sameName = 0;
        for (Module candidate : ModuleManager.getInstance().getModules()) {
            if (candidate.getName().equalsIgnoreCase(module.getName())) sameName++;
        }
        // Legacy name-based bindings are only safe when the name is unique.
        if (sameName <= 1) {
            Integer legacy = CUSTOM_KEYBINDS.get(module.getName());
            return legacy != null ? legacy : -1;
        }
        return -1;
    }

    public boolean isWaitingForKeybind() {
        return bindingModule != null;
    }

    public boolean captureKeybind(int keyCode) {
        if (bindingModule == null) return false;
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            bindingModule = null;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            setKeybindFor(bindingModule, -1);
        } else {
            setKeybindFor(bindingModule, keyCode);
        }
        bindingModule = null;
        return true;
    }

    public ClickGUI() {
        super(Text.literal("AbyssClient ClickGUI"));
        collectAllModules();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Xoa lop mo (blur) va lop lam toi nen game
    }

    private static void addUniqueModule(Map<String, Module> map, Module m) {
        if (m == null) return;
        // Keep one live instance per class. Different classes with the same
        // display name are retained and labelled V2/V3 in the menu.
        map.putIfAbsent(m.getClass().getName(), m);
    }

    private static List<Module> collectAllModules() {
        Map<String, Module> unique = new LinkedHashMap<>();
        ModuleManager manager = ModuleManager.getInstance();
        List<Module> liveModules = manager.getModules();

        // Use the canonical instances that ModuleManager actually ticks.
        for (Module mod : liveModules) {
            addUniqueModule(unique, mod);
        }

        // Register only source classes missing from the manager. This keeps
        // fallback entries functional instead of creating GUI-only instances.
        for (String fqcn : KNOWN_MODULE_CLASSES) {
            if (unique.containsKey(fqcn)) continue;

            Module existing = FALLBACK_INSTANCES.get(fqcn);
            if (existing == null) {
                try {
                    Class<?> cls = Class.forName(fqcn);
                    Object inst = cls.getDeclaredConstructor().newInstance();
                    if (inst instanceof Module mod) {
                        ModuleSettingsStore.load(mod);
                        FALLBACK_INSTANCES.put(fqcn, mod);
                        existing = mod;
                    }
                } catch (Exception ignored) {}
            }

            if (existing != null) {
                boolean alreadyRegistered = false;
                for (Module registered : liveModules) {
                    if (registered != null && registered.getClass() == existing.getClass()) {
                        alreadyRegistered = true;
                        break;
                    }
                }
                if (!alreadyRegistered) liveModules.add(existing);
                addUniqueModule(unique, existing);
            }
        }

        return new ArrayList<>(unique.values());
    }

    private static Map<Module, String> buildMenuModuleLabels(List<Module> modules) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        Map<String, Integer> indices = new LinkedHashMap<>();
        Map<Module, String> labels = new java.util.IdentityHashMap<>();

        for (Module module : modules) {
            if (module == null || module.getName() == null) continue;
            String key = module.getName().toLowerCase(java.util.Locale.ROOT);
            totals.put(key, totals.getOrDefault(key, 0) + 1);
        }

        for (Module module : modules) {
            if (module == null || module.getName() == null) continue;
            String name = module.getName();
            String key = name.toLowerCase(java.util.Locale.ROOT);
            int index = indices.getOrDefault(key, 0) + 1;
            indices.put(key, index);
            int total = totals.getOrDefault(key, 0);
            labels.put(module, total > 1 && index > 1 ? name + " V" + index : name);
        }

        return labels;
    }

    private List<Module> getModulesByCategory(Category cat, List<Module> source) {
        List<Module> out = new ArrayList<>();
        for (Module m : source) {
            if (getCategory(m) == cat) {
                out.add(m);
            }
        }
        return out;
    }

    private Category getCategory(Module m) {
        try {
            Method method = m.getClass().getMethod("getCategory");
            Object val = method.invoke(m);
            if (val instanceof Category c) return c;
        } catch (Exception ignored) {}
        try {
            Field f = m.getClass().getField("category");
            Object val = f.get(m);
            if (val instanceof Category c) return c;
        } catch (Exception ignored) {}
        Category[] vals = Category.values();
        return vals.length > 0 ? vals[0] : null;
    }

    private String getBindText(Module m) {
        if (bindingModule == m) return "Press key";
        int k = getKeybindFor(m);
        if (k > 0) return "K:" + k;
        return "";
    }

    private boolean isModuleEnabled(Module m) {
        try {
            Method method = m.getClass().getMethod("isEnabled");
            Object val = method.invoke(m);
            if (val instanceof Boolean b) return b;
        } catch (Exception ignored) {}
        return false;
    }

    private void toggleModule(Module m) {
        try {
            Method method = m.getClass().getMethod("toggle");
            method.invoke(m);
        } catch (Exception ignored) {}
    }

    private void drawBorder(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + 1, color);
        context.fill(x, y + h - 1, x + w, y + h, color);
        context.fill(x, y, x + 1, y + h, color);
        context.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        hoveredModule = null;

        List<Module> allModules = collectAllModules();
        Map<Module, String> moduleLabels = buildMenuModuleLabels(allModules);
        Category[] cats = Category.values();
        int colW = 128;
        int gap = 8;
        int totalW = cats.length * colW + Math.max(0, cats.length - 1) * gap;
        int startX = Math.max(8, (this.width - totalW) / 2);
        int startY = 24;
        int rowH = 15;
        int visibleCount = Math.max(6, (this.height - startY - 50) / rowH);

        for (int i = 0; i < cats.length; i++) {
            Category cat = cats[i];
            int px = startX + i * (colW + gap);
            List<Module> mods = getModulesByCategory(cat, allModules);
            int panelH = 18 + Math.max(1, Math.min(visibleCount, mods.size())) * rowH + 4;

            context.fill(px, startY, px + colW, startY + panelH, BG_PANEL);
            context.fill(px, startY, px + colW, startY + 15, BG_HEADER);
            drawBorder(context, px, startY, colW, panelH, BORDER_LOTUS);

            String title = cat.name() + " (" + mods.size() + ")";
            context.drawTextWithShadow(this.textRenderer, title, px + 5, startY + 4, TEXT_ACTIVE);

            int scroll = categoryScroll.getOrDefault(cat, 0);
            int maxScroll = Math.max(0, mods.size() - visibleCount);
            if (scroll > maxScroll) scroll = maxScroll;
            if (scroll < 0) scroll = 0;
            categoryScroll.put(cat, scroll);

            int drawRows = Math.min(visibleCount, mods.size());
            for (int r = 0; r < drawRows; r++) {
                Module mod = mods.get(scroll + r);
                int ry = startY + 16 + r * rowH;
                boolean isHover = mouseX >= px + 2 && mouseX <= px + colW - 2 && mouseY >= ry && mouseY < ry + rowH;
                if (isHover) {
                    hoveredModule = mod;
                }

                boolean enabled = isModuleEnabled(mod);
                int rBg = isHover ? ROW_HOVER : (enabled ? ROW_ON : ROW_OFF);
                context.fill(px + 2, ry, px + colW - 2, ry + rowH - 1, rBg);

                int nameCol = enabled ? TEXT_ON : TEXT_OFF;
                context.drawTextWithShadow(this.textRenderer, moduleLabels.getOrDefault(mod, mod.getName()), px + 5, ry + 3, nameCol);

                String bind = getBindText(mod);
                if (!bind.isEmpty()) {
                    int bw = this.textRenderer.getWidth(bind);
                    context.drawTextWithShadow(this.textRenderer, bind, px + colW - bw - 5, ry + 3, TEXT_MUTED);
                }
            }
        }

        if (selectedModule instanceof Xray) {
            renderXrayConfig(context, mouseX, mouseY);
        } else if (selectedModule instanceof FOVV2) {
            renderFovConfig(context, mouseX, mouseY);
        } else if (selectedModule != null) {
            renderGenericSettings(context, mouseX, mouseY);
        }

        String controls = bindingModule == null
            ? "LMB: Toggle   RMB: Settings   MMB: Bind"
            : "Press a key to bind  |  Backspace: Clear  |  Escape: Cancel";
        context.drawTextWithShadow(this.textRenderer, controls, 8,
            this.height - 14, bindingModule == null ? TEXT_MUTED : TEXT_ON);

        super.render(context, mouseX, mouseY, delta);
    }

    private int[] getFovPanelRect() {
        int w = 180;
        int h = 58;
        int x = Math.max(8, this.width - w - 10);
        int y = Math.max(24, this.height - h - 12);
        return new int[]{x, y, w, h};
    }

    private void renderFovConfig(DrawContext context, int mouseX, int mouseY) {
        FOVV2 fov = (FOVV2) selectedModule;
        int[] rect = getFovPanelRect();
        int x = rect[0], y = rect[1], w = rect[2], h = rect[3];
        context.fill(x, y, x + w, y + h, BG_PANEL);
        context.fill(x, y, x + w, y + 15, BG_HEADER);
        drawBorder(context, x, y, w, h, BORDER_LOTUS);
        context.drawTextWithShadow(this.textRenderer, "FOV V2 Settings", x + 6, y + 4, TEXT_ACTIVE);
        context.drawTextWithShadow(this.textRenderer, "FOV: " + (int) fov.getFov(), x + 8, y + 30, TEXT_ON);
        context.fill(x + 92, y + 21, x + 128, y + 46, ROW_OFF);
        context.fill(x + 136, y + 21, x + 172, y + 46, ROW_OFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "-5", x + 110, y + 29, TEXT_ACTIVE);
        context.drawCenteredTextWithShadow(this.textRenderer, "+5", x + 154, y + 29, TEXT_ACTIVE);
    }

    private int getVisibleSettingCount(Module module) {
        return Math.min(8, module == null ? 0 : module.getSettings().size());
    }

    private int[] getGenericSettingsRect(Module module) {
        int visible = getVisibleSettingCount(module);
        int w = 204;
        int footer = module != null && module.getSettings().size() > visible ? 14 : 0;
        int h = 20 + visible * 16 + 4 + footer;
        int x = Math.max(8, this.width - w - 10);
        int y = Math.max(24, this.height - h - 12);
        return new int[]{x, y, w, h};
    }

    private void renderGenericSettings(DrawContext context, int mouseX, int mouseY) {
        if (selectedModule == null || selectedModule.getSettings().isEmpty()) return;

        int[] rect = getGenericSettingsRect(selectedModule);
        int x = rect[0], y = rect[1], w = rect[2], h = rect[3];
        List<Setting> settings = selectedModule.getSettings();
        int visible = getVisibleSettingCount(selectedModule);
        int maxScroll = Math.max(0, settings.size() - visible);
        settingScroll = Math.max(0, Math.min(settingScroll, maxScroll));

        context.fill(x, y, x + w, y + h, BG_PANEL);
        context.fill(x, y, x + w, y + 15, BG_HEADER);
        drawBorder(context, x, y, w, h, BORDER_LOTUS);

        String title = selectedModule.getName() + " Settings";
        context.drawTextWithShadow(this.textRenderer, title, x + 6, y + 4, TEXT_ACTIVE);

        for (int row = 0; row < visible; row++) {
            int index = settingScroll + row;
            Setting setting = settings.get(index);
            int ry = y + 18 + row * 16;
            boolean hover = mouseX >= x + 4 && mouseX <= x + w - 4
                && mouseY >= ry && mouseY < ry + 15;
            context.fill(x + 4, ry, x + w - 4, ry + 14,
                hover ? ROW_HOVER : ROW_OFF);

            context.drawTextWithShadow(this.textRenderer, setting.getName(),
                x + 8, ry + 3, TEXT_OFF);

            String value = setting.formatValue();
            int valueWidth = this.textRenderer.getWidth(value);
            context.drawTextWithShadow(this.textRenderer, value,
                x + w - valueWidth - 8, ry + 3, TEXT_ON);
        }

        if (settings.size() > visible) {
            String scrollText = (settingScroll + 1) + "-" + (settingScroll + visible)
                + "/" + settings.size();
            int sw = this.textRenderer.getWidth(scrollText);
            context.drawTextWithShadow(this.textRenderer, scrollText,
                x + w - sw - 6, y + h - 11, TEXT_MUTED);
        }
    }

    private boolean handleGenericSettingsClick(Click click) {
        if (selectedModule == null || selectedModule.getSettings().isEmpty()) return false;

        int[] rect = getGenericSettingsRect(selectedModule);
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        int x = rect[0], y = rect[1], w = rect[2], h = rect[3];

        if (mouseX < x || mouseX > x + w || mouseY < y || mouseY > y + h) {
            return false;
        }

        int visible = getVisibleSettingCount(selectedModule);
        if (mouseY < y + 18 || mouseY >= y + 18 + visible * 16) {
            return true;
        }
        int row = (int) ((mouseY - (y + 18)) / 16);
        int index = settingScroll + row;
        List<Setting> settings = selectedModule.getSettings();
        if (row >= 0 && row < visible && index >= 0 && index < settings.size()) {
            Setting setting = settings.get(index);
            switch (setting.getType()) {
                case BOOLEAN -> setting.toggleBool();
                case MODE -> setting.cycleMode();
                case NUMBER -> setting.stepValue(button == 1 ? -1 : 1);
            }
            ModuleSettingsStore.save(selectedModule);
        }
        return true;
    }

    private int[] getXrayPanelRect() {
        int w = 180;
        int h = 196;
        int x = Math.max(8, this.width - w - 10);
        int y = Math.max(24, this.height - h - 12);
        return new int[]{x, y, w, h};
    }

    private Object[][] getXrayEntries(Xray xray) {
        return new Object[][]{
            {"Coal Ore", (Runnable) () -> xray.coalOre = !xray.coalOre, xray.coalOre},
            {"Iron Ore", (Runnable) () -> xray.ironOre = !xray.ironOre, xray.ironOre},
            {"Gold Ore", (Runnable) () -> xray.goldOre = !xray.goldOre, xray.goldOre},
            {"Diamond Ore", (Runnable) () -> xray.diamondOre = !xray.diamondOre, xray.diamondOre},
            {"Emerald Ore", (Runnable) () -> xray.emeraldOre = !xray.emeraldOre, xray.emeraldOre},
            {"Lapis Ore", (Runnable) () -> xray.lapisOre = !xray.lapisOre, xray.lapisOre},
            {"Redstone Ore", (Runnable) () -> xray.redstoneOre = !xray.redstoneOre, xray.redstoneOre},
            {"Copper Ore", (Runnable) () -> xray.copperOre = !xray.copperOre, xray.copperOre},
            {"Quartz/Debris", (Runnable) () -> xray.quartzAndDebris = !xray.quartzAndDebris, xray.quartzAndDebris},
            {"Chests", (Runnable) () -> xray.chests = !xray.chests, xray.chests},
            {"Spawners", (Runnable) () -> xray.spawners = !xray.spawners, xray.spawners}
        };
    }

    private void renderXrayConfig(DrawContext context, int mouseX, int mouseY) {
        Xray xray = (Xray) selectedModule;
        int[] rect = getXrayPanelRect();
        int x = rect[0], y = rect[1], w = rect[2], h = rect[3];

        context.fill(x, y, x + w, y + h, BG_PANEL);
        context.fill(x, y, x + w, y + 15, BG_HEADER);
        drawBorder(context, x, y, w, h, BORDER_LOTUS);
        context.drawTextWithShadow(this.textRenderer, "Config Xray (Ores)", x + 6, y + 4, TEXT_ACTIVE);

        Object[][] entries = getXrayEntries(xray);
        for (int i = 0; i < entries.length; i++) {
            String label = (String) entries[i][0];
            boolean on = (Boolean) entries[i][2];
            int iy = y + 18 + i * 15;
            boolean hover = mouseX >= x + 4 && mouseX <= x + w - 4 && mouseY >= iy && mouseY < iy + 14;
            context.fill(x + 4, iy, x + w - 4, iy + 13, hover ? ROW_HOVER : (on ? ROW_ON : ROW_OFF));
            context.drawTextWithShadow(this.textRenderer, label, x + 8, iy + 2, on ? TEXT_ON : TEXT_OFF);
            String st = on ? "ON" : "OFF";
            int sw = this.textRenderer.getWidth(st);
            context.drawTextWithShadow(this.textRenderer, st, x + w - sw - 8, iy + 2, on ? TEXT_ON : TEXT_MUTED);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (selectedModule instanceof FOVV2 fov) {
            int[] rect = getFovPanelRect();
            int x = rect[0], y = rect[1];
            if (mouseX >= x && mouseX <= x + rect[2] && mouseY >= y && mouseY <= y + rect[3]) {
                if (mouseY >= y + 21 && mouseY <= y + 46) {
                    if (mouseX >= x + 92 && mouseX <= x + 128) {
                        fov.setFov(fov.getFov() - 5);
                        ModuleSettingsStore.save(fov);
                    } else if (mouseX >= x + 136 && mouseX <= x + 172) {
                        fov.setFov(fov.getFov() + 5);
                        ModuleSettingsStore.save(fov);
                    }
                }
                return true;
            }
        }
        if (selectedModule != null
                && !(selectedModule instanceof Xray)
                && !(selectedModule instanceof FOVV2)
                && handleGenericSettingsClick(click)) {
            return true;
        }

        if (selectedModule instanceof Xray xray) {
            int[] rect = getXrayPanelRect();
            int x = rect[0], y = rect[1], w = rect[2], h = rect[3];
            if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h) {
                Object[][] entries = getXrayEntries(xray);
                for (int i = 0; i < entries.length; i++) {
                    int iy = y + 18 + i * 15;
                    if (mouseX >= x + 4 && mouseX <= x + w - 4 && mouseY >= iy && mouseY < iy + 14) {
                        ((Runnable) entries[i][1]).run();
                        ModuleSettingsStore.save(xray);
                        return true;
                    }
                }
                return true;
            }
        }

        if (hoveredModule != null) {
            if (button == 0) {
                toggleModule(hoveredModule);
                return true;
            } else if (button == 1) {
                selectedModule = (selectedModule == hoveredModule) ? null : hoveredModule;
                settingScroll = 0;
                return true;
            } else if (button == 2) {
                bindingModule = hoveredModule;
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (selectedModule != null
                && !(selectedModule instanceof Xray)
                && !(selectedModule instanceof FOVV2)
                && !selectedModule.getSettings().isEmpty()) {
            int[] rect = getGenericSettingsRect(selectedModule);
            int visible = getVisibleSettingCount(selectedModule);
            if (mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                    && mouseY >= rect[1] && mouseY <= rect[1] + rect[3]) {
                int maxScroll = Math.max(0, selectedModule.getSettings().size() - visible);
                int direction = verticalAmount > 0 ? -1 : 1;
                settingScroll = Math.max(0, Math.min(maxScroll, settingScroll + direction));
                return true;
            }
        }

        Category[] cats = Category.values();
        int colW = 128;
        int gap = 8;
        int totalW = cats.length * colW + Math.max(0, cats.length - 1) * gap;
        int startX = Math.max(8, (this.width - totalW) / 2);
        int startY = 24;

        for (int i = 0; i < cats.length; i++) {
            int px = startX + i * (colW + gap);
            if (mouseX >= px && mouseX <= px + colW && mouseY >= startY && mouseY <= this.height - 20) {
                Category cat = cats[i];
                int cur = categoryScroll.getOrDefault(cat, 0);
                int deltaScroll = verticalAmount > 0 ? -1 : 1;
                categoryScroll.put(cat, Math.max(0, cur + deltaScroll));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }
}
