package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class PortalGodMode extends Module {
    private final Setting s0 = addAndReturn(Setting.bool("KeepInvulnerable", true));

    public PortalGodMode() {
        super("PortalGodMode", "PortalGodMode (EXPLOIT)", Category.EXPLOIT);
        addSetting(Setting.bool("CancelTeleportConfirm", true));
        setVietnamese("Bất tử qua cổng", "Tùy chỉnh chi tiết cho Bất tử qua cổng (PortalGodMode)");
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
