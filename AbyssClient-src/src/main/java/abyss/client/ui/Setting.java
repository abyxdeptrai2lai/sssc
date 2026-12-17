package abyss.client.ui;

import java.util.List;

public class Setting {
    public enum Type {
        BOOLEAN,
        MODE,
        NUMBER
    }

    private final String name;
    private final Type type;
    private boolean boolVal;
    private int modeIdx;
    private final List<String> modes;
    private int numVal;
    private final int minVal;
    private final int maxVal;
    private final int stepVal;

    public static Setting bool(String name, boolean defaultVal) {
        return new Setting(name, Type.BOOLEAN, defaultVal, 0, List.of(), 0, 0, 1, 1);
    }

    public static Setting mode(String name, List<String> modes, int defaultIdx) {
        List<String> safe = (modes == null || modes.isEmpty()) ? List.of("Normal") : modes;
        int idx = Math.max(0, Math.min(safe.size() - 1, defaultIdx));
        return new Setting(name, Type.MODE, false, idx, safe, 0, 0, safe.size() - 1, 1);
    }

    public static Setting number(String name, int defaultVal, int minVal, int maxVal, int stepVal) {
        int step = Math.max(1, stepVal);
        int clamped = Math.max(minVal, Math.min(maxVal, defaultVal));
        return new Setting(name, Type.NUMBER, false, 0, List.of(), clamped, minVal, maxVal, step);
    }

    private Setting(String name, Type type, boolean boolVal, int modeIdx, List<String> modes,
                    int numVal, int minVal, int maxVal, int stepVal) {
        this.name = name;
        this.type = type;
        this.boolVal = boolVal;
        this.modeIdx = modeIdx;
        this.modes = modes;
        this.numVal = numVal;
        this.minVal = minVal;
        this.maxVal = maxVal;
        this.stepVal = stepVal;
    }

    public String getName() { return name; }
    public Type getType() { return type; }

    public boolean isEnabled() { return boolVal; }
    public void setBool(boolean v) { this.boolVal = v; }
    public void toggleBool() { this.boolVal = !this.boolVal; }

    public String getMode() {
        if (modes.isEmpty()) return "Normal";
        return modes.get(modeIdx % modes.size());
    }

    public int getModeIndex() {
        return modeIdx;
    }

    public void setModeIndex(int index) {
        if (modes.isEmpty()) {
            modeIdx = 0;
            return;
        }
        modeIdx = Math.max(0, Math.min(modes.size() - 1, index));
    }

    public void cycleMode() {
        if (!modes.isEmpty()) {
            modeIdx = (modeIdx + 1) % modes.size();
        }
    }

    public int getValue() { return numVal; }
    public void setValue(int v) {
        this.numVal = Math.max(minVal, Math.min(maxVal, v));
    }

    public void stepValue(int dir) {
        int next = numVal + (dir >= 0 ? stepVal : -stepVal);
        if (next > maxVal) next = minVal;
        if (next < minVal) next = maxVal;
        this.numVal = next;
    }

    public String formatValue() {
        return switch (type) {
            case BOOLEAN -> boolVal ? "ON" : "OFF";
            case MODE -> getMode();
            case NUMBER -> String.valueOf(numVal);
        };
    }
}
