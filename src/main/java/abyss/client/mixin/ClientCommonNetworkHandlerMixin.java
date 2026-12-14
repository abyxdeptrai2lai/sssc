package abyss.client.mixin;

import abyss.client.util.PacketBypass;
import abyss.client.module.pack.Blink;
import abyss.client.module.pack.NoSwing;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonNetworkHandler.class)
public class ClientCommonNetworkHandlerMixin {
    @Inject(method = "sendPacket(Lnet/minecraft/network/packet/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void onSendPacket(Packet<?> packet, CallbackInfo ci) {
        if (Blink.shouldHold(packet) || NoSwing.shouldBlockServerPacket(packet) || PacketBypass.shouldBlock(packet)) {
            ci.cancel();
        }
    }
}
