package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.ui.Setting;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.Vec3d;

public class BoatFly extends Module {
    private final Setting boatSpeed = addAndReturn(Setting.number("BoatSpeed", 2.0, 1.0, 10.0, 0.5));
    private final Setting verticalLift = addAndReturn(Setting.bool("VerticalLift", true));
    private final Setting horizontalSpeed = addAndReturn(Setting.number("BoatHorizSpeed", 3.0, 1.0, 15.0, 0.5));
    private final Setting verticalSpeed = addAndReturn(Setting.number("BoatVertSpeed", 2.0, 1.0, 10.0, 0.5));
    private final Setting glideFallSpeed = addAndReturn(Setting.number("GlideFallSpeed", 1.0, 0.0, 5.0, 0.1));
    private final Setting cancelGravity = addAndReturn(Setting.bool("CancelGravity", true));
    @SuppressWarnings("unused")
    private final Setting antiKickPacket = addAndReturn(Setting.bool("AntiKickPacket", false));
    private BoatEntity controlledBoat;

    public BoatFly() {
        super("BoatFly", "Control boat movement in the air", Category.SURVIVAL);
        setVietnamese("Bay bằng thuyền", "Điều khiển thuyền lên, xuống và di chuyển ngang");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    @Override
    protected void onDisable() {
        restoreBoat();
    }

    private void restoreBoat() {
        if (controlledBoat != null) {
            controlledBoat.setNoGravity(false);
            controlledBoat = null;
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            restoreBoat();
            return;
        }
        if (!(mc.player.getVehicle() instanceof BoatEntity boat)) {
            restoreBoat();
            return;
        }
        if (controlledBoat != null && controlledBoat != boat) restoreBoat();
        controlledBoat = boat;
        boat.setNoGravity(cancelGravity.isEnabled());

        if (mc.currentScreen != null) {
            boat.setVelocity(Vec3d.ZERO);
            return;
        }

        double forward = (mc.options.forwardKey.isPressed() ? 1.0 : 0.0)
            - (mc.options.backKey.isPressed() ? 1.0 : 0.0);
        double strafe = (mc.options.rightKey.isPressed() ? 1.0 : 0.0)
            - (mc.options.leftKey.isPressed() ? 1.0 : 0.0);
        double length = Math.hypot(forward, strafe);
        if (length > 1.0) { forward /= length; strafe /= length; }

        double yaw = Math.toRadians(mc.player.getYaw());
        double lookX = -Math.sin(yaw);
        double lookZ = Math.cos(yaw);
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        double horizontal = horizontalSpeed.getDoubleValue() * 0.1 * (boatSpeed.getDoubleValue() / 2.0);
        double vx = (lookX * forward + rightX * strafe) * horizontal;
        double vz = (lookZ * forward + rightZ * strafe) * horizontal;

        double vy = cancelGravity.isEnabled() ? 0.0 : boat.getVelocity().y;
        if (verticalLift.isEnabled()) {
            if (mc.options.jumpKey.isPressed()) vy = verticalSpeed.getDoubleValue() * 0.05;
            else if (mc.options.sneakKey.isPressed()) vy = -verticalSpeed.getDoubleValue() * 0.05;
            else if (cancelGravity.isEnabled()) vy = 0.0;
        } else if (cancelGravity.isEnabled()) {
            vy = -glideFallSpeed.getDoubleValue() * 0.02;
        }

        boat.setYaw(mc.player.getYaw());
        boat.setVelocity(vx, vy, vz);
    }
}
