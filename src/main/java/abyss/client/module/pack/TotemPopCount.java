package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;
import abyss.client.module.ModuleManager;
import abyss.client.ui.Setting;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

public class TotemPopCount extends Module {
    private final Setting showChat = addAndReturn(Setting.bool("ShowChat", true));
    private final Setting resetOnDeath = addAndReturn(Setting.bool("ResetOnDeath", true));
    private final Setting announceInChat = addAndReturn(Setting.bool("AnnounceInChat", true));
    private final Setting includeSelf = addAndReturn(Setting.bool("IncludeSelf", true));
    private final Map<UUID, Integer> popCounts = new ConcurrentHashMap<>();

    public TotemPopCount() {
        super("TotemPopCount", "Count player totem activations from entity status events", Category.PVP);
        setVietnamese("Đếm vỡ Totem", "Đếm số lần người chơi kích hoạt Totem và thông báo trong chat");
    }

    private Setting addAndReturn(Setting setting) {
        addSetting(setting);
        return setting;
    }

    public static void handlePop(Entity entity) {
        if (!(entity instanceof PlayerEntity player)) return;
        TotemPopCount module = null;
        for (Module candidate : ModuleManager.getInstance().getModules()) {
            if (candidate instanceof TotemPopCount counter && counter.isEnabled()) {
                module = counter;
                break;
            }
        }
        if (module == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return;
        if (!module.includeSelf.isEnabled() && player.getUuid().equals(client.player.getUuid())) return;

        int count = module.popCounts.merge(player.getUuid(), 1, Integer::sum);
        if (module.showChat.isEnabled() && module.announceInChat.isEnabled() && client.inGameHud != null) {
            client.inGameHud.getChatHud().addMessage(Text.literal(
                player.getName().getString() + " popped " + count + " totem" + (count == 1 ? "" : "s")));
        }
    }

    public int getPopCount(UUID playerId) {
        return playerId == null ? 0 : popCounts.getOrDefault(playerId, 0);
    }

    public Map<UUID, Integer> getPopCounts() {
        return Map.copyOf(popCounts);
    }

    public static void handleDeath(Entity entity) {
        if (!(entity instanceof PlayerEntity player)) return;
        for (Module candidate : ModuleManager.getInstance().getModules()) {
            if (candidate instanceof TotemPopCount counter && counter.isEnabled()
                    && counter.resetOnDeath.isEnabled()) {
                counter.popCounts.remove(player.getUuid());
                return;
            }
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || !resetOnDeath.isEnabled()) return;
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (!player.isAlive()) popCounts.remove(player.getUuid());
        }
    }
}
