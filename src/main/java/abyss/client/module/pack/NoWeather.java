package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class NoWeather extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("ClearRain", true));
    private final Setting s1 = addAndReturn(Setting.bool("ClearSnow", true));

    public NoWeather() {
        super("NoWeather", "NoWeather (ESP)", Category.ESP);
        addSetting(Setting.mode("WeatherType", java.util.List.of("Clear", "Rain", "Thunder"), 0));
        setVietnamese("Bỏ hiệu ứng thời tiết", "Tùy chỉnh chi tiết cho Bỏ hiệu ứng thời tiết (NoWeather)");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
