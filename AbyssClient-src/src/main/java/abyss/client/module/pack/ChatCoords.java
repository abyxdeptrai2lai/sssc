package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class ChatCoords extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("IncludeDimension", true));
    private final Setting s1 = addAndReturn(Setting.bool("IncludeYaw", false));

    public ChatCoords() {
        super("ChatCoords", "ChatCoords (MISC)", Category.MISC);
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
