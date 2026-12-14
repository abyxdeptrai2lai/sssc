package abyss.client.mixin;

import abyss.client.module.pack.TotemPopCount;
import abyss.client.module.pack.ChatCoords;
import abyss.client.module.pack.Waypoints;
import abyss.client.modules.impl.PingSpoof;
import abyss.client.module.pack.Velocity;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import abyss.client.module.pack.TPSMeter;
import abyss.client.module.pack.ChatCoords;
import abyss.client.module.pack.Waypoints;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    private static final ScheduledExecutorService ABYSS$PING_SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "Abyss-PingSpoof");
        t.setDaemon(true);
        return t;
    });

    @Inject(method = "sendChatMessage(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$chatCoords(String content, CallbackInfo ci) {
        if (Waypoints.processCommand(content) || ChatCoords.processOutgoing(content)) ci.cancel();
    }

    @Inject(method = "onEntityStatus", at = @At("TAIL"), require = 0)
    private void abyss$countTotemPop(EntityStatusS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.world == null) return;
        if (packet.getStatus() == 35) TotemPopCount.handlePop(packet.getEntity(mc.world));
        else if (packet.getStatus() == 3) TotemPopCount.handleDeath(packet.getEntity(mc.world));
    }

    @Inject(method = "onEntityVelocityUpdate", at = @At("TAIL"), require = 0)
    private void abyss$onEntityVelocityUpdate(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null
                && packet.getEntityId() == mc.player.getId()) {
            Velocity.applyPacketVelocity();
        }
    }

    @Inject(method = "sendChatMessage(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$handleChatCommands(String message, CallbackInfo ci) {
        if (ChatCoords.processOutgoing(message) || Waypoints.processCommand(message)) ci.cancel();
    }

    @Inject(method = "onWorldTimeUpdate(Lnet/minecraft/network/packet/s2c/play/WorldTimeUpdateS2CPacket;)V", at = @At("TAIL"), require = 0)
    private void abyss$recordTps(WorldTimeUpdateS2CPacket packet, CallbackInfo ci) {
        TPSMeter.recordWorldTimeUpdate();
    }

    @Inject(method = "onKeepAlive", at = @At("HEAD"), require = 0)
    private void abyss$onKeepAlive(KeepAliveS2CPacket packet, CallbackInfo ci) {
        if (!PingSpoof.isActive()) return;
        int d = PingSpoof.getDelayMs();
        if (d > 0) {
            ABYSS$PING_SCHEDULER.schedule(() -> {}, d, TimeUnit.MILLISECONDS);
        }
    }
}
