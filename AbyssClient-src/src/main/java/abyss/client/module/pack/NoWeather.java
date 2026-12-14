package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class NoWeather extends Module {
    private static NoWeather instance;

    private final Setting clearRainSetting = addAndReturn(Setting.bool("ClearRain", true));
    private final Setting clearSnowSetting = addAndReturn(Setting.bool("ClearSnow", true));
    private final Setting weatherTypeSetting = addAndReturn(Setting.mode("WeatherType", java.util.List.of("Clear", "Rain", "Thunder"), 0));

    public NoWeather() {
        super("NoWeather", "Hides selected local weather rendering", Category.ESP);
        setVietnamese("Bỏ hiệu ứng thời tiết", "Ẩn hiệu ứng thời tiết hiển thị trên máy của bạn");
        instance = this;
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public static NoWeather getInstance() {
        return instance;
    }

    public boolean shouldHideWeather() {
        return clearRainSetting.isEnabled() || clearSnowSetting.isEnabled()
            || !"Clear".equals(weatherTypeSetting.getMode());
    }

    @Override
    public void onTick() {
        // Weather rendering is handled by WorldRendererMixin.
    }
}
