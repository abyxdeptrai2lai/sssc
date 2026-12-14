package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;

public class Velocity extends Module {
    private static Velocity instance;
    public static boolean isActive() { return instance != null && instance.isEnabled(); }

    public static void applyPacketVelocity() {
        if (!isActive() || mc.player == null) return;
        Setting h = instance.getSetting("HorizontalPct");
        Setting v = instance.getSetting("VerticalPct");
        Setting oldH = instance.getSetting("Horizontal%");
        Setting oldV = instance.getSetting("Vertical%");
        Setting aliasH = instance.getSetting("VelHorizontal");
        Setting aliasV = instance.getSetting("VelVertical");
        double horizontal = (h != null ? h.getDoubleValue()
            : aliasH != null ? aliasH.getDoubleValue() : oldH != null ? oldH.getDoubleValue() : 0.0) / 100.0;
        double vertical = (v != null ? v.getDoubleValue()
            : aliasV != null ? aliasV.getDoubleValue() : oldV != null ? oldV.getDoubleValue() : 0.0) / 100.0;
        Setting zeroY = instance.getSetting("ZeroVerticalOnly");
        Setting zeroX = instance.getSetting("ZeroHorizontalOnly");
        if (zeroY != null && zeroY.isEnabled()) vertical = 0.0;
        if (zeroX != null && zeroX.isEnabled()) horizontal = 0.0;
        Setting chanceSetting = instance.getSetting("Chance%");
        if (chanceSetting != null && java.util.concurrent.ThreadLocalRandom.current().nextInt(100)
                >= Math.max(0, Math.min(100, chanceSetting.getValue()))) return;
        var velocity = mc.player.getVelocity();
        mc.player.setVelocity(velocity.x * horizontal, velocity.y * vertical, velocity.z * horizontal);
    }
    private final Setting s0 = addAndReturn(Setting.number("Horizontal%", 0, 0, 100, 10));
    private final Setting s1 = addAndReturn(Setting.number("Vertical%", 0, 0, 100, 10));

        private final Setting extraSet0_7544 = addAndReturn(Setting.mode("KnockbackMode", java.util.List.of("Packet", " Grim", "Cancel"), 0));
    private final Setting extraSet1_5932 = addAndReturn(Setting.bool("WaterPush", true));
    private final Setting extOpt_0_8535;
    private final Setting extOpt_1_3374;
    private final Setting extOpt_2_4802;
    private final Setting extOpt_3_572;
    private final Setting modCustomOpt_0_3792;
    private final Setting modCustomOpt_1_206;
    private final Setting modCustomOpt_2_242;
    private final Setting modCustomOpt_3_9304;
    private final Setting modCustomOpt_4_8333;
public Velocity() {
        super("Velocity", "Velocity (PVP)", Category.PVP);
        addSetting(Setting.mode("Mode", java.util.List.of("Normal", "Reduce", "Grim"), 0));
        addSetting(Setting.number("HorizontalPct", 0, 0, 100, 5));
        addSetting(Setting.number("VerticalPct", 0, 0, 100, 5));
        addSetting(Setting.bool("KnockbackPackets", true));
        addSetting(Setting.bool("ExplosionVelocity", true));
        addSetting(Setting.bool("PistonPush", true));
        this.modCustomOpt_0_3792 = addAndReturn(Setting.mode("VelType", java.util.List.of("Zero", "Reduce", "Grim"), 0));
        this.modCustomOpt_1_206 = addAndReturn(Setting.bool("ZeroVerticalOnly", false));
        this.modCustomOpt_2_242 = addAndReturn(Setting.bool("ZeroHorizontalOnly", false));
        this.modCustomOpt_3_9304 = addAndReturn(Setting.number("VelHorizontal", 0, 0, 100, 5));
        this.modCustomOpt_4_8333 = addAndReturn(Setting.number("VelVertical", 0, 0, 100, 5));
        this.extOpt_0_8535 = addAndReturn(Setting.bool("CancelExplosions", true));
        this.extOpt_1_3374 = addAndReturn(Setting.bool("CancelFishing", true));
        this.extOpt_2_4802 = addAndReturn(Setting.bool("CancelPushes", true));
        this.extOpt_3_572 = addAndReturn(Setting.number("Chance%", 100, 10, 100, 10));
        setVietnamese("Giảm đẩy lùi", "Tùy chỉnh chi tiết cho Giảm đẩy lùi (Velocity)");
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
