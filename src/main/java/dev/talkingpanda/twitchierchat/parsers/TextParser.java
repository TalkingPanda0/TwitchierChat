package dev.talkingpanda.twitchierchat.parsers;

import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.Nullable;


public interface TextParser {

    String getStart();

    @Nullable String getEnd();

    @Nullable MutableComponent parse(String input);

    @Nullable
    default MutableComponent parse(MutableComponent input) {
        return input;
    }

    default boolean comboable() {
        return false;
    }

    // Convert ComponentContents created by this parser back to a string for sending to player
    default @Nullable String undo(ComponentContents input, Style style) {
        return null;
    }
}

