package abyss.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import java.util.Comparator;

public class CombatUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static PlayerEntity getBestTarget(double range, String priority) {
        if (mc.world == null || mc.player == null) return null;
        Comparator<PlayerEntity> comparator = switch (priority) {
            case "Health" -> Comparator.comparingDouble(LivingEntity::getHealth);
            default -> Comparator.comparingDouble(p -> mc.player.distanceTo(p));
        };

        return mc.world.getPlayers().stream()
                .filter(p -> p != mc.player)
                .filter(p -> !p.isSpectator() && p.isAlive())
                .filter(p -> mc.player.distanceTo(p) <= range)
                .min(comparator)
                .orElse(null);
    }

    public static Entity getBestTarget(double range) {
        return getBestTarget(range, "Distance");
    }
}
