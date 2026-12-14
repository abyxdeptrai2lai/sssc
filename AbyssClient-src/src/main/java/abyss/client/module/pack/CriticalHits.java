package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.item.SwordItem;
import net.minecraft.item.AxeItem;
import net.minecraft.util.hit.HitResult;
import java.util.List;

public class CriticalHits extends Module {
    private final Setting critMode = addAndReturn(Setting.mode("CritMode", List.of("Jump", "MiniHop"), 0));
    private final Setting weaponOnly = addAndReturn(Setting.bool("WeaponOnly", true));
    private final Setting pauseOnLiquid = addAndReturn(Setting.bool("PauseOnLiquid", true));
    private final Setting pauseOnLadder = addAndReturn(Setting.bool("PauseOnLadder", true));
    private int cooldown;

    public CriticalHits() {
        super("CriticalHits", "Jumps before a targeted attack to create a falling-hit opportunity", Category.PVP);
        setVietnamese("Đánh chí mạng", "Nhảy trước đòn đánh để tạo cơ hội gây sát thương chí mạng khi rơi xuống");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null || mc.world == null || mc.options == null) return;
        if (cooldown > 0) { cooldown--; return; }
        if (!mc.options.attackKey.isPressed() || mc.crosshairTarget == null
                || mc.crosshairTarget.getType() != HitResult.Type.ENTITY) return;
        if (weaponOnly.isEnabled()
                && !(mc.player.getMainHandStack().getItem() instanceof SwordItem)
                && !(mc.player.getMainHandStack().getItem() instanceof AxeItem)) return;
        if (pauseOnLiquid.isEnabled() && (mc.player.isTouchingWater() || mc.player.isInLava())) return;
        if (pauseOnLadder.isEnabled() && mc.player.isClimbing()) return;
        if (!mc.player.isOnGround() || mc.player.hasVehicle()) return;

        if (critMode.getModeIndex() == 1) {
            var velocity = mc.player.getVelocity();
            mc.player.setVelocity(velocity.x, 0.22, velocity.z);
        } else {
            mc.player.jump();
        }
        cooldown = 8;
    }
}
