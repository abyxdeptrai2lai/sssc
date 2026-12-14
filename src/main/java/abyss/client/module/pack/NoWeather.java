package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

public class NoWeather extends Module {
    private static NoWeather instance;
    public static boolean isActive() { return instance != null && instance.isEnabled(); }

    public static boolean shouldHideWeather() {
        if (!isActive()) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.world == null || mc.player == null || !mc.world.isRaining()) return false;
        BlockPos pos = mc.player.getBlockPos();
        Biome.Precipitation type = mc.world.getBiome(pos).value().getPrecipitation(pos);
        boolean snow = type == Biome.Precipitation.SNOW;
        String mode = instance.getSetting("WeatherType") == null
            ? "Clear" : instance.getSetting("WeatherType").getMode();
        if ("Rain".equalsIgnoreCase(mode) || "Thunder".equalsIgnoreCase(mode)) {
            return snow && instance.s1.isEnabled();
        }
        return snow ? instance.s1.isEnabled() : instance.s0.isEnabled();
    }
    private final Setting s0 = addAndReturn(Setting.bool("ClearRain", true));
    private final Setting s1 = addAndReturn(Setting.bool("ClearSnow", true));

    public NoWeather() {
        super("NoWeather", "NoWeather (ESP)", Category.ESP);
        instance = this;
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
