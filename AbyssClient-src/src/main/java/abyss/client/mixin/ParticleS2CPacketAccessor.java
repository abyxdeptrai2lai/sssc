package abyss.client.mixin;

import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ParticleS2CPacket.class)
public interface ParticleS2CPacketAccessor {
    @Accessor("x") double abyss$getX();
    @Accessor("y") double abyss$getY();
    @Accessor("z") double abyss$getZ();
}
