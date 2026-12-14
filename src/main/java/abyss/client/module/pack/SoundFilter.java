package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.sound.SoundInstance;

public class SoundFilter extends Module {
    private static SoundFilter instance;
    public static boolean shouldMute(SoundInstance sound) {
        if (instance == null || !instance.isEnabled() || sound == null || sound.getId() == null) return false;
        String id = sound.getId().getPath().toLowerCase(java.util.Locale.ROOT);
        if (id.contains("thunder") && enabled("MuteThunder")) return true;
        if (id.contains("portal") && enabled("MutePortals")) return true;
        if ((id.contains("explode") || id.contains("explosion")) && enabled("MuteExplosions")) return true;
        if (id.contains("wither") && enabled("MuteWither")) return true;
        return id.contains("enderman") && enabled("MuteEnderman");
    }
    private static boolean enabled(String name) {
        Setting setting = instance == null ? null : instance.getSetting(name);
        return setting != null && setting.isEnabled();
    }
    private final Setting s0 = addAndReturn(Setting.bool("MuteThunder", true));
    private final Setting s1 = addAndReturn(Setting.bool("MutePortals", false));

    public SoundFilter() {
        super("SoundFilter", "SoundFilter (MISC)", Category.MISC);
        instance = this;
        addSetting(Setting.bool("MuteExplosions", false));
        addSetting(Setting.bool("MuteWither", true));
        addSetting(Setting.bool("MuteEnderman", true));
        setVietnamese("Lọc âm thanh", "Tùy chỉnh chi tiết cho Lọc âm thanh (SoundFilter)");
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
