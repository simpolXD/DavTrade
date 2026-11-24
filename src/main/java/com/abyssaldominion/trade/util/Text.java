/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  net.kyori.adventure.text.TextComponent
 *  net.kyori.adventure.text.TextComponent$Builder
 *  net.kyori.adventure.text.format.TextDecoration
 *  net.kyori.adventure.text.minimessage.MiniMessage
 *  net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
 *  net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
 */
package com.abyssaldominion.trade.util;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public final class Text {
    private static final LegacyComponentSerializer LEGACY_SECTION = LegacyComponentSerializer.builder().character('\u00a7').hexColors().build();
    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static volatile boolean smallCaps = true;

    private Text() {
    }

    public static void setSmallCaps(boolean enabled) {
        smallCaps = enabled;
    }

    public static boolean isSmallCaps() {
        return smallCaps;
    }

    public static Component parse(String input) {
        return Text.parse(input, false);
    }

    public static Component parseMenu(String input) {
        return Text.parse(input, smallCaps);
    }

    private static Component parse(String input, boolean transform) {
        Component parsed;
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        String prepared = Text.prepare(input);
        try {
            parsed = MINI.deserialize(prepared);
        }
        catch (Throwable ex) {
            parsed = LEGACY_SECTION.deserialize(input.replace('&', '\u00a7'));
        }
        return Text.restyle(parsed, transform);
    }

    public static Component menu(Component component) {
        if (component == null) {
            return Component.empty();
        }
        return Text.restyle(component, smallCaps);
    }

    public static List<Component> menu(List<Component> components) {
        ArrayList<Component> out = new ArrayList<Component>();
        if (components == null) {
            return out;
        }
        for (Component component : components) {
            out.add(Text.menu(component));
        }
        return out;
    }

    public static List<Component> parseList(List<String> input) {
        ArrayList<Component> out = new ArrayList<Component>();
        if (input == null) {
            return out;
        }
        for (String line : input) {
            out.add(Text.parse(line));
        }
        return out;
    }

    public static List<Component> parseMenuList(List<String> input) {
        ArrayList<Component> out = new ArrayList<Component>();
        if (input == null) {
            return out;
        }
        for (String line : input) {
            out.add(Text.parseMenu(line));
        }
        return out;
    }

    public static String plain(Component component) {
        return component == null ? "" : PlainTextComponentSerializer.plainText().serialize(component);
    }

    public static String strip(String input) {
        return input == null ? "" : Text.plain(Text.parse(input));
    }

    public static String toLegacyHex(Component component) {
        if (component == null) {
            return "";
        }
        String out = LEGACY_SECTION.serialize(component);
        out = Text.collapseHex(out);
        return out.replace('\u00a7', '&');
    }

    private static String collapseHex(String input) {
        StringBuilder builder = new StringBuilder(input.length());
        int i = 0;
        while (i < input.length()) {
            char c = input.charAt(i);
            if (c == '\u00a7' && i + 1 < input.length() && (input.charAt(i + 1) == 'x' || input.charAt(i + 1) == 'X')) {
                int j;
                StringBuilder hex = new StringBuilder();
                for (j = i + 2; j < input.length() && hex.length() < 6 && input.charAt(j) == '\u00a7'; j += 2) {
                    hex.append(input.charAt(j + 1));
                }
                if (hex.length() == 6) {
                    builder.append("&#").append((CharSequence)hex);
                    i = j;
                    continue;
                }
                builder.append(c);
                ++i;
                continue;
            }
            builder.append(c);
            ++i;
        }
        return builder.toString();
    }

    private static String prepare(String input) {
        String source = input.replace('\u00a7', '&');
        StringBuilder out = new StringBuilder(source.length() + 8);
        int i = 0;
        while (i < source.length()) {
            char c = source.charAt(i);
            if (c != '&') {
                out.append(c);
                ++i;
                continue;
            }
            if (i + 7 < source.length() && source.charAt(i + 1) == '#' && Text.isHex(i + 2, source)) {
                out.append('<').append(source, i + 1, i + 8).append('>');
                i += 8;
                continue;
            }
            if (i + 1 < source.length() && (source.charAt(i + 1) == 'x' || source.charAt(i + 1) == 'X') && Text.looksLikeLegacyHex(source, i)) {
                out.append("<#").append(Text.legacyHexAt(source, i)).append('>');
                i += 14;
                continue;
            }
            if (i + 1 >= source.length()) {
                out.append(c);
                ++i;
                continue;
            }
            String tag = Text.legacyTag(source.charAt(i + 1));
            if (tag != null) {
                out.append('<').append(tag).append('>');
                i += 2;
                continue;
            }
            out.append(c);
            ++i;
        }
        return out.toString();
    }

    private static boolean isHex(int start, String source) {
        if (start + 6 > source.length()) {
            return false;
        }
        for (int i = start; i < start + 6; ++i) {
            char c = Character.toLowerCase(source.charAt(i));
            if (c >= '0' && c <= '9' || c >= 'a' && c <= 'f') continue;
            return false;
        }
        return true;
    }

    private static boolean looksLikeLegacyHex(String source, int start) {
        int found;
        if (start + 14 > source.length()) {
            return false;
        }
        int index = start + 2;
        for (found = 0; index + 1 < source.length() && found < 6; ++found) {
            if (source.charAt(index) != '&') {
                return false;
            }
            index += 2;
        }
        return found == 6;
    }

    private static String legacyHexAt(String source, int start) {
        StringBuilder hex = new StringBuilder(6);
        int index = start + 2;
        while (hex.length() < 6 && index + 1 < source.length()) {
            hex.append(source.charAt(index + 1));
            index += 2;
        }
        return hex.toString();
    }

    private static String legacyTag(char code) {
        return switch (Character.toLowerCase(code)) {
            case '0' -> "black";
            case '1' -> "dark_blue";
            case '2' -> "dark_green";
            case '3' -> "dark_aqua";
            case '4' -> "dark_red";
            case '5' -> "dark_purple";
            case '6' -> "gold";
            case '7' -> "gray";
            case '8' -> "dark_gray";
            case '9' -> "blue";
            case 'a' -> "green";
            case 'b' -> "aqua";
            case 'c' -> "red";
            case 'd' -> "light_purple";
            case 'e' -> "yellow";
            case 'f' -> "white";
            case 'k' -> "obfuscated";
            case 'l' -> "bold";
            case 'm' -> "strikethrough";
            case 'n' -> "underlined";
            case 'o' -> "!italic";
            case 'r' -> "reset";
            default -> null;
        };
    }

    private static Component restyle(Component component, boolean transform) {
        if (component == null) {
            return Component.empty();
        }
        if (component instanceof TextComponent) {
            TextComponent text = (TextComponent)component;
            String content = transform ? Text.smallCaps(text.content()) : text.content();
            TextComponent.Builder builder = (TextComponent.Builder)Component.text().content(content).style(text.style().decoration(TextDecoration.ITALIC, false));
            for (Component child : text.children()) {
                builder.append(Text.restyle(child, transform));
            }
            return builder.build();
        }
        Component base = component.style(component.style().decoration(TextDecoration.ITALIC, false));
        if (!base.children().isEmpty()) {
            return base;
        }
        Component out = base;
        for (Component child : component.children()) {
            out = out.append(Text.restyle(child, transform));
        }
        return out;
    }

    public static String smallCaps(String input) {
        if (input == null || input.isEmpty()) {
            return input == null ? "" : input;
        }
        StringBuilder builder = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); ++i) {
            builder.append(Text.smallCap(input.charAt(i)));
        }
        return builder.toString();
    }

    private static char smallCap(char c) {
        char lower = Character.toLowerCase(c);
        if (c != ' ' && (c < 'A' || c > 'Z' && c < 'a' || c > 'z')) {
            return c;
        }
        return switch (lower) {
            case 'a' -> '\u1d00';
            case 'b' -> '\u0299';
            case 'c' -> '\u1d04';
            case 'd' -> '\u1d05';
            case 'e' -> '\u1d07';
            case 'f' -> '\ua730';
            case 'g' -> '\u0262';
            case 'h' -> '\u029c';
            case 'i' -> '\u026a';
            case 'j' -> '\u1d0a';
            case 'k' -> '\u1d0b';
            case 'l' -> '\u029f';
            case 'm' -> '\u1d0d';
            case 'n' -> '\u0274';
            case 'o' -> '\u1d0f';
            case 'p' -> '\u1d18';
            case 'q' -> 'Q';
            case 'r' -> '\u0280';
            case 's' -> '\ua731';
            case 't' -> '\u1d1b';
            case 'u' -> '\u1d1c';
            case 'v' -> '\u1d20';
            case 'w' -> '\u1d21';
            case 'x' -> 'x';
            case 'y' -> '\u028f';
            case 'z' -> '\u1d22';
            default -> c;
        };
    }
}

