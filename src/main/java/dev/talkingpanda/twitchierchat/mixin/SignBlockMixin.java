package dev.talkingpanda.twitchierchat.mixin;

import dev.talkingpanda.twitchierchat.TwitchierChat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SignBlock.class)
public class SignBlockMixin {
    @Inject(method = "openTextEdit", at = @At("HEAD"))
    public void undo(Player player, SignBlockEntity sign, boolean isFrontText, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        var text = sign.getText(isFrontText);
        var messages = text.getMessages(false);
        for (int i = 0; i < messages.length; i++) {
            var message = messages[i];
            var formatted = TwitchierChat.undoParsers(message);
            if (formatted == null) continue;
            text = text.setMessage(i, Component.literal(formatted));
        }
        if (isFrontText) {
            sign.frontText = text;
        } else {
            sign.backText = text;
        }

        ((ServerPlayer) player).connection.send(ClientboundBlockEntityDataPacket.create(sign));
    }
}
