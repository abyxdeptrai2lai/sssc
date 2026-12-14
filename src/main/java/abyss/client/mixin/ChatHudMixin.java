package abyss.client.mixin;

import abyss.client.module.pack.AutoGG;
import abyss.client.module.pack.BetterChat;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public class ChatHudMixin {
    @org.spongepowered.asm.mixin.injection.ModifyVariable(
            method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private Text abyss$formatChat(Text message) { return BetterChat.format(message); }

    @org.spongepowered.asm.mixin.injection.ModifyVariable(
            method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private Text abyss$formatSignedChat(Text message) { return BetterChat.format(message); }

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$filterChatStack(Text message, CallbackInfo ci) {
        if (BetterChat.shouldSuppress(message)) ci.cancel();
    }

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void abyss$filterSignedChat(Text message, MessageSignatureData signature, MessageIndicator indicator, CallbackInfo ci) {
        if (BetterChat.shouldSuppress(message)) ci.cancel();
    }

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("TAIL"), require = 0)
    private void abyss$autoGg(Text message, CallbackInfo ci) {
        if (message != null) AutoGG.handleIncomingText(message.getString());
    }

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("TAIL"), require = 0)
    private void abyss$autoGgSigned(Text message, MessageSignatureData signature, MessageIndicator indicator, CallbackInfo ci) {
        if (message != null) AutoGG.handleIncomingText(message.getString());
    }
}
