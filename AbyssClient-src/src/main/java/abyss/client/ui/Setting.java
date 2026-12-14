package abyss.client.ui;

import java.math.BigDecimal;
import java.util.List;

public class Setting {
    public enum Type { BOOLEAN, MODE, NUMBER }

    private final String name;
    private final Type type;
    private boolean boolVal;
    private int modeIdx;
    private final List<String> modes;
    private double numVal;
    private final double minVal;
    private final double maxVal;
    private final double stepVal;

    public static Setting bool(String name, boolean defaultVal) {
        return new Setting(name, Type.BOOLEAN, defaultVal, 0, List.of(), 0, 0, 1, 1);
    }

    public static Setting mode(String name, List<String> modes, int defaultIdx) {
        List<String> safe = (modes == null || modes.isEmpty()) ? List.of("Normal") : modes;
        int idx = Math.max(0, Math.min(safe.size() - 1, defaultIdx));
        return new Setting(name, Type.MODE, false, idx, safe, 0, 0, safe.size() - 1, 1);
    }

    public static Setting number(String name, int defaultVal, int minVal, int maxVal, int stepVal) {
        return number(name, (double) defaultVal, minVal, maxVal, stepVal);
    }

    public static Setting number(String name, double defaultVal, double minVal, double maxVal, double stepVal) {
        double step = Math.max(0.01, stepVal);
        double clamped = clamp(defaultVal, minVal, maxVal);
        return new Setting(name, Type.NUMBER, false, 0, List.of(), clamped, minVal, maxVal, step);
    }

    private Setting(String name, Type type, boolean boolVal, int modeIdx, List<String> modes,
                    double numVal, double minVal, double maxVal, double stepVal) {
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

    private static double clamp(double value, double min, double max) {
        if (!Double.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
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

    public void cycleMode() {
        if (!modes.isEmpty()) modeIdx = (modeIdx + 1) % modes.size();
    }

    public int getModeIndex() { return modeIdx; }
    public void setModeIndex(int index) {
        if (!modes.isEmpty()) modeIdx = Math.max(0, Math.min(modes.size() - 1, index));
    }

    // Kept for existing modules that use whole-number settings.
    public int getValue() { return (int) Math.round(numVal); }
    public double getDoubleValue() { return numVal; }

    public void setValue(int value) { setDoubleValue(value); }
    public void setDoubleValue(double value) {
        this.numVal = BigDecimal.valueOf(clamp(value, minVal, maxVal))
            .setScale(2, java.math.RoundingMode.HALF_UP).doubleValue();
    }

    public void stepValue(int dir) {
        double next = numVal + (dir >= 0 ? stepVal : -stepVal);
        if (next > maxVal + 1.0E-9) next = minVal;
        if (next < minVal - 1.0E-9) next = maxVal;
        setDoubleValue(next);
    }

    public String formatValue() {
        return switch (type) {
            case BOOLEAN -> boolVal ? "ON" : "OFF";
            case MODE -> getMode();
            case NUMBER -> BigDecimal.valueOf(numVal).stripTrailingZeros().toPlainString();
        };
    }
}
