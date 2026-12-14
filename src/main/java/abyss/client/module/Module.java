package abyss.client.module;

import abyss.client.Category;
import abyss.client.ui.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;

public class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting> settings = new ArrayList<>();
    private String viName;
    private String viDescription;
    private boolean enabled = false;
    private int key = -1;

    public Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.viName = name;
        this.viDescription = description;
    }

    public void setVietnamese(String viName, String viDescription) {
        if (viName != null && !viName.isBlank()) this.viName = viName;
        if (viDescription != null && !viDescription.isBlank()) this.viDescription = viDescription;
    }

    public String getViName() { return viName; }
    public String getViDescription() { return viDescription; }

    public void addSetting(Setting s) {
        if (s != null) settings.add(s);
    }

    public List<Setting> getSettings() {
        return settings;
    }

    public Setting getSetting(String settingName) {
        for (Setting s : settings) {
            if (s.getName().equalsIgnoreCase(settingName)) {
                return s;
            }
        }
        return null;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        try {
            if (enabled) onEnable();
            else onDisable();
        } catch (Exception ignored) {}
    }

    public void toggle() {
        setEnabled(!this.enabled);
    }

    public int getKey() { return key; }
    public void setKey(int key) { this.key = key; }

    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick() {}

    private String viNameCache = null;
    private String viDescCache = null;

    public void _setVietnameseCompat(String viName, String viDesc) {
        this.viNameCache = viName;
        this.viDescCache = viDesc;
    }

    public String getVietnameseName() {
        return (viNameCache != null && !viNameCache.isEmpty()) ? viNameCache : getName();
    }

    public String getVietnameseDescription() {
        return (viDescCache != null) ? viDescCache : "";
    }

}
