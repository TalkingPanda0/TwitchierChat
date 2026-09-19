package dev.talkingpanda.twitchierchat.parsers;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.contents.ObjectContents;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.regex.Pattern;

public class PlayerParser implements TextParser {

    private static final Pattern namePattern = Pattern.compile("^\\w{3,16}$");

    private static MutableComponent getPlayerHead(String player) {
        var headObject = new PlayerSprite(ResolvableProfile.createUnresolved(player), true);
        return Component.object(headObject).setStyle(Style.EMPTY.withHoverEvent(new HoverEvent.ShowText(Component.object(headObject).append(" " + player))).withClickEvent(new ClickEvent.CopyToClipboard("<" + player + ">")).withColor(ChatFormatting.WHITE));
    }


    @Override
    public String getStart() {
        return "<";
    }

    @Override
    public @Nullable String getEnd() {
        return ">";
    }

    @Override
    public @Nullable MutableComponent parse(String input) {
        String name = input.substring(1, input.length() - 1);
        if (!namePattern.matcher(name).matches()) return null;
        return getPlayerHead(name);
    }

    @Override
    public @Nullable String undo(ComponentContents input, Style style) {
        if (!(input instanceof ObjectContents)) return null;
        var contents = ((ObjectContents) input).contents();
        if (!(contents instanceof PlayerSprite)) return null;

        Optional<String> player = ((PlayerSprite) contents).player().name();
        return player.map(s -> "<" + s + ">").orElse(null);

    }
}
