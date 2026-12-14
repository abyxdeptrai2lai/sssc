package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Freecam extends Module {
    public static final int DEFAULT_KEY = GLFW.GLFW_KEY_O;
    private static Freecam instance;

    public double moveSpeed = 0.85;
    private Vec3d camPos = null;

    public Freecam() {
        super("Freecam", "Free camera movement (default key O)", Category.ESP);
        setKey(DEFAULT_KEY);
        instance = this;
    }

    public static Freecam getInstance() {
        return instance;
    }

    public static boolean isActive() {
        return instance != null && instance.isEnabled();
    }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        camPos = (mc != null && mc.player != null) ? mc.player.getEyePos() : null;
    }

    @Override
    public void onDisable() {
        camPos = null;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null || mc.currentScreen != null) return;

        if (camPos == null) camPos = mc.player.getEyePos();

        double forward = 0.0;
        double strafe = 0.0;
        double vertical = 0.0;

        if (mc.options.forwardKey.isPressed()) forward += 1.0;
        if (mc.options.backKey.isPressed()) forward -= 1.0;
        if (mc.options.rightKey.isPressed()) strafe += 1.0;
        if (mc.options.leftKey.isPressed()) strafe -= 1.0;
        if (mc.options.jumpKey.isPressed()) vertical += 1.0;
        if (mc.options.sneakKey.isPressed()) vertical -= 1.0;

        double speed = moveSpeed * (mc.options.sprintKey.isPressed() ? 1.8 : 1.0);
        double radYaw = Math.toRadians(mc.player.getYaw());
        double lookX = -Math.sin(radYaw);
        double lookZ = Math.cos(radYaw);
        double rightX = -Math.cos(radYaw);
        double rightZ = -Math.sin(radYaw);
        double length = Math.hypot(forward, strafe);
        if (length > 1.0) {
            forward /= length;
            strafe /= length;
        }

        camPos = camPos.add(
            (lookX * forward + rightX * strafe) * speed,
            vertical * speed * 0.75,
            (lookZ * forward + rightZ * strafe) * speed
        );
    }

    public Vec3d getCamPos() {
        return camPos;
    }
}
