package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.effect.StatusEffects;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public class Jesus extends Module {
    private final Setting waterMode = addAndReturn(Setting.mode("WaterMode", List.of("Solid", "Dolphin", "Bounce"), 0));
    private final Setting workOnLava = addAndReturn(Setting.bool("WorkOnLava", true));
    private final Setting dipOnSneak = addAndReturn(Setting.bool("DipOnSneak", true));
    private final Setting fireProtectCheck = addAndReturn(Setting.bool("FireProtectCheck", true));

    public Jesus() {
        super("Jesus", "Keeps the player supported at the surface of water or protected lava", Category.SURVIVAL);
        setVietnamese("Đi trên mặt nước", "Giữ người chơi trên bề mặt nước; có thể hỗ trợ dung nham khi có kháng lửa");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.options == null) return;
        boolean inWater = mc.player.isTouchingWater();
        boolean inLava = mc.player.isInLava() && workOnLava.isEnabled();
        if (!inWater && !inLava) return;
        if (inLava && fireProtectCheck.isEnabled()
                && !mc.player.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) return;
        if (dipOnSneak.isEnabled() && mc.options.sneakKey.isPressed()) return;

        Vec3d velocity = mc.player.getVelocity();
        double y = 0.0;
        switch (waterMode.getModeIndex()) {
            case 1 -> y = mc.options.jumpKey.isPressed() ? 0.16 : 0.0;
            case 2 -> y = velocity.y < -0.02 ? 0.12 : 0.0;
            default -> y = 0.0;
        }
        mc.player.setVelocity(velocity.x, y, velocity.z);
        if (mc.player.isOnGround() || mc.player.getBlockPos().getY() > 0) {
            mc.player.fallDistance = 0.0f;
        }
    }
}
