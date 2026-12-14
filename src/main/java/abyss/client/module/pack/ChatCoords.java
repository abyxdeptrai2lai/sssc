package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class ChatCoords extends Module {
    private static ChatCoords instance;
    public static boolean processOutgoing(String message) {
        ChatCoords module = instance;
        MinecraftClient client = MinecraftClient.getInstance();
        if (module == null || !module.isEnabled() || client == null || client.player == null
                || message == null || !(message.equalsIgnoreCase("!coords") || message.equalsIgnoreCase("#coords"))) {
            return false;
        }
        StringBuilder output = new StringBuilder(String.format(java.util.Locale.ROOT, "XYZ: %.1f %.1f %.1f",
            client.player.getX(), client.player.getY(), client.player.getZ()));
        if (module.s0.isEnabled() && client.world != null) {
            output.append(" | ").append(client.world.getRegistryKey().getValue());
        }
        if (module.s1.isEnabled()) {
            output.append(String.format(java.util.Locale.ROOT, " | Yaw: %.1f Pitch: %.1f",
                client.player.getYaw(), client.player.getPitch()));
        }
        if (module.getSetting("WhisperOnly") != null && module.getSetting("WhisperOnly").isEnabled()) {
            if (client.inGameHud != null) client.inGameHud.getChatHud().addMessage(Text.literal(output.toString()));
        } else if (client.getNetworkHandler() != null) {
            client.getNetworkHandler().sendChatMessage(output.toString());
        }
        return true;
    }
    private final Setting s0 = addAndReturn(Setting.bool("IncludeDimension", true));
    private final Setting s1 = addAndReturn(Setting.bool("IncludeYaw", false));

    public ChatCoords() {
        super("ChatCoords", "ChatCoords (MISC)", Category.MISC);
        instance = this;
        addSetting(Setting.bool("WhisperOnly", false));
        setVietnamese("Chia sẻ tọa độ", "Tùy chỉnh chi tiết cho Chia sẻ tọa độ (ChatCoords)");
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
