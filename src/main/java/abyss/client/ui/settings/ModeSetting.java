package abyss.client.ui.settings;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting {
    public int index;
    public List<String> modes;

    public ModeSetting(String name, String defaultMode, String... modes) {
        super(name, true);
        this.modes = Arrays.asList(modes);
        int found = this.modes.indexOf(defaultMode);
        this.index = Math.max(0, found);
    }

    public String getMode() {
        return modes.get(index);
    }

    public void cycle() {
        index = (index + 1) % modes.size();
    }
}
