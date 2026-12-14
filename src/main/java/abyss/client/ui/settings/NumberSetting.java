package abyss.client.ui.settings;

public class NumberSetting extends Setting {
    public double value;
    public double min;
    public double max;
    public double increment;

    public NumberSetting(String name, double value, double min, double max, double increment) {
        super(name, true);
        this.value = value;
        this.min = min;
        this.max = max;
        this.increment = increment;
    }

    public void step(double delta) {
        double next = Math.max(min, Math.min(max, value + delta));
        this.value = Math.round(next * 100.0) / 100.0;
    }
}
