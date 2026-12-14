package abyss.client.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Intentionally inactive: hitbox expansion was reverted to preserve the original
 * HitboxExpand module. This class remains only to keep stale source references harmless.
 */
@Mixin(Entity.class)
public abstract class EntityHitboxExpandMixin {
}
