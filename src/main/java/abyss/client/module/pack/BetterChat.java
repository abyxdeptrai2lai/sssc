package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.text.Text;

public class BetterChat extends Module {
    private static BetterChat instance;
    private static String lastMessage = "";
    private static long lastMessageAt;
    public static boolean isActive() { return instance != null && instance.isEnabled(); }
    public static int maxMessages(int vanillaLimit) {
        return isActive() && enabled("InfiniteHistory") ? Math.max(vanillaLimit, 1000) : vanillaLimit;
    }
    public static Text format(Text message) {
        if (!isActive() || message == null || !enabled("Timestamps")) return message;
        String time = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        return Text.literal("§8[" + time + "] §r").append(message);
    }
    public static boolean shouldSuppress(Text message) {
        if (!isActive() || message == null || !(enabled("NoStackSpam") || enabled("AntiSpamStack"))) return false;
        String current = message.getString();
        long now = System.currentTimeMillis();
        boolean duplicate = current.equals(lastMessage) && now - lastMessageAt < 1200L;
        lastMessage = current;
        lastMessageAt = now;
        return duplicate;
    }
    private static boolean enabled(String name) {
        Setting setting = instance == null ? null : instance.getSetting(name);
        return setting != null && setting.isEnabled();
    }
    private final Setting s0 = addAndReturn(Setting.bool("NoStackSpam", true));
    private final Setting s1 = addAndReturn(Setting.bool("Timestamps", true));

    public BetterChat() {
        super("BetterChat", "BetterChat (MISC)", Category.MISC);
        instance = this;
        addSetting(Setting.bool("InfiniteHistory", true));
        addSetting(Setting.bool("AntiSpamStack", true));
        setVietnamese("Chat gọn đẹp", "Tùy chỉnh chi tiết cho Chat gọn đẹp (BetterChat)");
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
