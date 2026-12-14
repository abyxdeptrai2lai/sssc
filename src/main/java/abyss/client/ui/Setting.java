package abyss.client.ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
        List<String> safe = (modes == null || modes.isEmpty()) ? List.of("Normal") : List.copyOf(modes);
        int idx = Math.max(0, Math.min(safe.size() - 1, defaultIdx));
        return new Setting(name, Type.MODE, false, idx, safe, 0, 0, safe.size() - 1, 1);
    }

    public static Setting number(String name, int defaultVal, int minVal, int maxVal, int stepVal) {
        return number(name, (double) defaultVal, (double) minVal, (double) maxVal, (double) Math.max(1, stepVal));
    }

    public static Setting number(String name, double defaultVal, double minVal, double maxVal, double stepVal) {
        double safeMin = Math.min(minVal, maxVal);
        double safeMax = Math.max(minVal, maxVal);
        double safeStep = Double.isFinite(stepVal) && stepVal > 0 ? stepVal : 0.1;
        double safeDefault = Double.isFinite(defaultVal) ? defaultVal : safeMin;
        return new Setting(name, Type.NUMBER, false, 0, List.of(),
            clamp(safeDefault, safeMin, safeMax), safeMin, safeMax, safeStep);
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
    public void setBool(boolean value) { boolVal = value; }
    public void toggleBool() { boolVal = !boolVal; }

    public String getMode() {
        return modes.isEmpty() ? "Normal" : modes.get(Math.max(0, Math.min(modeIdx, modes.size() - 1)));
    }

    public void cycleMode() {
        if (!modes.isEmpty()) modeIdx = (modeIdx + 1) % modes.size();
    }

    public int getModeIndex() { return modeIdx; }
    public void setModeIndex(int index) {
        if (!modes.isEmpty()) modeIdx = Math.max(0, Math.min(modes.size() - 1, index));
    }

    /** Integer compatibility accessor for existing modules with whole-number settings. */
    public int getValue() { return (int) Math.round(numVal); }
    public double getDoubleValue() { return numVal; }
    public double getMinValue() { return minVal; }
    public double getMaxValue() { return maxVal; }

    public void setValue(int value) { setDoubleValue(value); }
    public void setValue(double value) { setDoubleValue(value); }
    public void setDoubleValue(double value) {
        numVal = BigDecimal.valueOf(clamp(value, minVal, maxVal))
            .setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().doubleValue();
    }

    public void stepValue(int direction) {
        double next = numVal + (direction >= 0 ? stepVal : -stepVal);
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
