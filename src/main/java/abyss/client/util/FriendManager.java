package abyss.client.util;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.PlayerEntity;

public final class FriendManager {
    private static final Set<UUID> FRIENDS = ConcurrentHashMap.newKeySet();
    private FriendManager() {}
    public static boolean isFriend(PlayerEntity player) {
        return player != null && FRIENDS.contains(player.getUuid());
    }
    public static boolean toggle(PlayerEntity player) {
        if (player == null) return false;
        UUID id = player.getUuid();
        if (FRIENDS.remove(id)) return false;
        FRIENDS.add(id);
        return true;
    }
}
