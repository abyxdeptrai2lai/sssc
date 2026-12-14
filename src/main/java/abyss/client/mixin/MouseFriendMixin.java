package abyss.client.mixin;

import abyss.client.module.pack.MiddleClickFriend;
import abyss.client.util.FriendManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseFriendMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void abyss$toggleFriend(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_MIDDLE || action != GLFW.GLFW_PRESS) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null || mc.currentScreen != null
                || !MiddleClickFriend.isActive()
                || !(mc.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof PlayerEntity target)
                || target == mc.player) return;
        if (MiddleClickFriend.ignoreDuringDamage() && mc.player.hurtTime > 0) return;
        boolean added = FriendManager.toggle(target);
        if (MiddleClickFriend.notifyChat()) {
            mc.player.sendMessage(Text.literal((added ? "Added friend: " : "Removed friend: ") + target.getName().getString()), false);
        }
    }
}
