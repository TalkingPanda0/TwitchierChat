package dev.talkingpanda.twitchierchat.parsers;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import org.jetbrains.annotations.Nullable;

public class
ltalicParser implements TextParser {

    @Override
    public boolean comboable() {
        return true;
    }

    @Override
    public String getStart() {
        return "***";
    }

    @Override
    public @Nullable String getEnd() {
        return "***";
    }

    @Override
    public @Nullable MutableComponent parse(String input) {
        return parse(Component.literal(input.substring(3, input.length() - 3)));
    }

    public @Nullable MutableComponent parse(MutableComponent input) {
        return input.setStyle(input.getStyle().withItalic(true).withBold(true));
    }

    @Override
    public @Nullable String undo(ComponentContents input, Style style) {
        if (!(input instanceof PlainTextContents) || !style.isBold() || !style.isItalic()) return null;
        String text = ((PlainTextContents) input).text();
        return "***" + text + "***";
    }
}
