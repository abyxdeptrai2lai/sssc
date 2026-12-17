package abyss.client.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("jumpingCooldown")
    int abyss$getJumpingCooldown();

    @Accessor("jumpingCooldown")
    void abyss$setJumpingCooldown(int value);
}
