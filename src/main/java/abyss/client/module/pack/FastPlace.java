package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.ItemStack;

public class FastPlace extends Module {
    private final Setting s0 = addAndReturn(Setting.number("PlaceInterval", 0, 0, 5, 1));
    private final Setting s1 = addAndReturn(Setting.bool("BlocksOnly", true));

    public FastPlace() {
        super("FastPlace", "FastPlace (SURVIVAL)", Category.SURVIVAL);
        addSetting(Setting.number("PlaceTickDelay", 0, 0, 4, 1));
        addSetting(Setting.bool("IncludeCrystals", true));
        addSetting(Setting.bool("IncludeXP", true));
        setVietnamese("Đặt block nhanh", "Giảm thời gian chờ đặt block ở phía client; máy chủ vẫn có thể giới hạn tốc độ.");
    }

    private Setting addAndReturn(Setting s) {
        addSetting(s);
        return s;
    }

    public static boolean isActive() {
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module instanceof FastPlace fastPlace && fastPlace.isEnabled()) return true;
        }
        return false;
    }

    public static int getDelay() {
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (!(module instanceof FastPlace fastPlace) || !fastPlace.isEnabled()) continue;
            Setting interval = fastPlace.getSetting("PlaceInterval");
            Setting tickDelay = fastPlace.getSetting("PlaceTickDelay");
            int a = interval == null ? 0 : interval.getValue();
            int b = tickDelay == null ? 0 : tickDelay.getValue();
            return Math.max(0, Math.max(a, b));
        }
        return 0;
    }

    public static boolean shouldAccelerate(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null
                || client.options == null || !client.options.useKey.isPressed()) return false;

        FastPlace active = null;
        for (Module module : ModuleManager.getInstance().getModules()) {
            if (module instanceof FastPlace fastPlace && fastPlace.isEnabled()) {
                active = fastPlace;
                break;
            }
        }
        if (active == null) return false;

        ItemStack main = client.player.getMainHandStack();
        ItemStack off = client.player.getOffHandStack();
        if (main.getItem() instanceof BlockItem || off.getItem() instanceof BlockItem) return true;

        Setting blocksOnly = active.getSetting("BlocksOnly");
        if (blocksOnly != null && blocksOnly.isEnabled()) return false;

        Setting crystals = active.getSetting("IncludeCrystals");
        Setting xp = active.getSetting("IncludeXP");
        boolean allowCrystals = crystals == null || crystals.isEnabled();
        boolean allowXp = xp == null || xp.isEnabled();

        return (allowCrystals && (main.getItem() instanceof EndCrystalItem || off.getItem() instanceof EndCrystalItem))
                || (allowXp && (main.getItem() instanceof ExperienceBottleItem || off.getItem() instanceof ExperienceBottleItem));
    }

    @Override
    public void onTick() {
        // The cooldown is adjusted by FastPlaceMixin while the use key is held.
    }
}
