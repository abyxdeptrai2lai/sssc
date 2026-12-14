package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.Vec3d;

public class BoatFly extends Module {
    private final Setting s0 = addAndReturn(Setting.number("BoatSpeed", 2, 1, 10, 1));
    private final Setting s1 = addAndReturn(Setting.bool("VerticalLift", true));
    private final Setting horizontalSpeed = addAndReturn(Setting.number("BoatHorizSpeed", 3, 1, 15, 1));
    private final Setting verticalSpeed = addAndReturn(Setting.number("BoatVertSpeed", 2, 1, 10, 1));
    private final Setting glideFallSpeed = addAndReturn(Setting.number("GlideFallSpeed", 1, 0, 5, 1));
    private final Setting cancelGravity = addAndReturn(Setting.bool("CancelGravity", true));
    private final Setting antiKick = addAndReturn(Setting.bool("AntiKickPacket", true));

    public BoatFly() {
        super("BoatFly", "BoatFly (SURVIVAL)", Category.SURVIVAL);
        setVietnamese("Bay bằng thuyền", "Điều khiển tốc độ ngang và dọc khi ngồi trên thuyền");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || !(mc.player.getVehicle() instanceof BoatEntity boat)) return;

        float yaw = mc.player.getYaw() * 0.017453292F;
        double forward = (mc.options.forwardKey.isPressed() ? 1.0 : 0.0)
            - (mc.options.backKey.isPressed() ? 1.0 : 0.0);
        double strafe = (mc.options.leftKey.isPressed() ? 1.0 : 0.0)
            - (mc.options.rightKey.isPressed() ? 1.0 : 0.0);
        double x = -Math.sin(yaw) * forward + Math.cos(yaw) * strafe;
        double z = Math.cos(yaw) * forward + Math.sin(yaw) * strafe;
        double length = Math.sqrt(x * x + z * z);
        if (length > 1.0) { x /= length; z /= length; }

        double speed = horizontalSpeed.getValue() / 10.0;
        if (horizontalSpeed.getValue() == 3 && s0.getValue() != 2) speed = s0.getValue() / 10.0;
        double y = cancelGravity.isEnabled() ? 0.0 : boat.getVelocity().y - glideFallSpeed.getValue() / 100.0;
        if (s1.isEnabled()) {
            if (mc.options.jumpKey.isPressed()) y = verticalSpeed.getValue() / 10.0;
            else if (mc.options.sneakKey.isPressed()) y = -verticalSpeed.getValue() / 10.0;
        }
        boat.setVelocity(new Vec3d(x * speed, y, z * speed));
    }
}
