package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class Waypoints extends Module {
    public record Waypoint(String name, Vec3d position, String dimension) {}

    private static Waypoints instance;
    private static final Map<String, Waypoint> WAYPOINTS = new LinkedHashMap<>();
    private final Setting s0 = addAndReturn(Setting.bool("ShowCoords", true));
    private final Setting s1 = addAndReturn(Setting.number("MaxWaypoints", 20, 5, 100, 5));

    public Waypoints() {
        super("Waypoints", "Waypoints (ESP)", Category.ESP);
        instance = this;
        addSetting(Setting.bool("AutoDeathWaypoint", true));
        addSetting(Setting.bool("ShowBeam", true));
        setVietnamese("Điểm đánh dấu", "Lưu và hiển thị điểm đánh dấu bằng lệnh !wp add <tên>, !wp list, !wp remove <tên>");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public static List<Waypoint> getWaypoints() {
        return List.copyOf(WAYPOINTS.values());
    }

    public static boolean showBeam() {
        return instance != null && instance.getSetting("ShowBeam") != null
            && instance.getSetting("ShowBeam").isEnabled();
    }

    public static boolean processCommand(String message) {
        Waypoints module = instance;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (module == null || !module.isEnabled() || mc == null || mc.player == null
                || mc.world == null || message == null || !message.trim().toLowerCase(Locale.ROOT).startsWith("!wp")) {
            return false;
        }

        String[] parts = message.trim().split("\\s+", 3);
        String action = parts.length > 1 ? parts[1].toLowerCase(Locale.ROOT) : "list";
        if ("add".equals(action)) {
            String name = parts.length > 2 && !parts[2].isBlank()
                ? parts[2].trim() : "Waypoint " + (WAYPOINTS.size() + 1);
            String key = name.toLowerCase(Locale.ROOT);
            if (!WAYPOINTS.containsKey(key) && WAYPOINTS.size() >= module.s1.getValue()) {
                notify(mc, "Đã đạt giới hạn " + module.s1.getValue() + " waypoint.");
            } else {
                WAYPOINTS.put(key, new Waypoint(name, mc.player.getPos(),
                    mc.world.getRegistryKey().getValue().toString()));
                notify(mc, "Đã lưu waypoint: " + name);
            }
        } else if ("remove".equals(action) && parts.length > 2) {
            Waypoint removed = WAYPOINTS.remove(parts[2].trim().toLowerCase(Locale.ROOT));
            notify(mc, removed == null ? "Không tìm thấy waypoint." : "Đã xóa: " + removed.name());
        } else if ("list".equals(action) || parts.length == 1) {
            if (WAYPOINTS.isEmpty()) {
                notify(mc, "Chưa có waypoint. Dùng !wp add <tên> để lưu vị trí.");
            } else {
                notify(mc, "Waypoint: " + String.join(", ",
                    WAYPOINTS.values().stream().map(Waypoint::name).toList()));
            }
        } else {
            notify(mc, "Dùng: !wp add <tên> | !wp list | !wp remove <tên>");
        }
        return true;
    }

    private static void notify(MinecraftClient mc, String message) {
        if (mc.inGameHud != null) {
            mc.inGameHud.getChatHud().addMessage(Text.literal("[Waypoints] " + message));
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
    }
}
