package abyss.client.mixin;

import abyss.client.module.pack.AntiCrashV2;
import abyss.client.modules.impl.PingSpoof;
import abyss.client.modules.impl.Velocity;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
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

    @Inject(method = "onParticle", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$onParticle(ParticleS2CPacket packet, CallbackInfo ci) {
        if (!AntiCrashV2.isActive()) return;
        ParticleS2CPacketAccessor data = (ParticleS2CPacketAccessor) packet;
        if (AntiCrashV2.isInvalidParticle(
                data.abyss$getX(), data.abyss$getY(), data.abyss$getZ(),
                packet.getOffsetX(), packet.getOffsetY(), packet.getOffsetZ(),
                packet.getSpeed(), packet.getCount())) {
            ci.cancel();
        }
    }

    @Inject(method = "onExplosion", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$onExplosion(ExplosionS2CPacket packet, CallbackInfo ci) {
        if (!AntiCrashV2.isActive()) return;
        var center = packet.center();
        if (AntiCrashV2.isInvalidExplosion(
                center.x, center.y, center.z, packet.radius(), packet.blockCount())) {
            ci.cancel();
        }
    }

    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$onEntityVelocityUpdate(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        if (!Velocity.isActive()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null && packet.getEntityId() == mc.player.getId()) {
            ci.cancel();
        }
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
