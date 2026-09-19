package dev.talkingpanda.twitchierchat.mixin;

import dev.talkingpanda.twitchierchat.TwitchierChat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SignBlock.class)
public class SignBlockMixin {
    @Inject(method = "openTextEdit", at = @At("HEAD"))
    public void undo(Player player, SignBlockEntity sign, SignTextSlot slot, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer)) {
            return;
        }

        var text = sign.getText(slot);
        var newText = text.asMutable();
        var messages = text.getMessages(false);
        for (int i = 0; i < messages.size(); i++) {
            var message = messages.get(i);
            var formatted = TwitchierChat.undoParsers(message);
            if (formatted == null) continue;
            newText = newText.setLine(i, Component.literal(formatted));
        }
        
        if (slot == SignTextSlot.FRONT) {
            sign.frontText = newText.asImmutable();
        } else {
            sign.backText = newText.asImmutable();
        }

        ((ServerPlayer) player).connection.send(ClientboundBlockEntityDataPacket.create(sign));
    }
}
