package de.omegazirkel.risingworld.advancedchat.chat;

import java.util.ArrayDeque;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ChatText {
    static final int MAX_LENGTH = 400;
    private static final Pattern TAG = Pattern.compile("</?(?:b|i|u|s)>|<color=#[a-fA-F0-9]{6}>|</color>");
    private static final Pattern MARKUP = Pattern.compile("<[^<>]*>");
    private static final Pattern CONTROLS = Pattern.compile("[\\p{Cc}\\p{Cs}\\u202A-\\u202E\\u2066-\\u2069]");

    private ChatText() { }

    static String identity(String value) {
        if (value == null) return "";
        String plain = plain(value);
        int length = plain.codePointCount(0, plain.length());
        return plain.substring(0, plain.offsetByCodePoints(0, Math.min(96, length)));
    }

    static String plain(String value) {
        return MARKUP.matcher(value).replaceAll("").replace('<', '‹').replace('>', '›')
                .replaceAll(CONTROLS.pattern(), "").strip();
    }

    static String content(String value, boolean richText) {
        if (value == null || value.length() > MAX_LENGTH || CONTROLS.matcher(value).find()) return null;
        String text = value.strip();
        if (plain(text).isBlank()) return null;
        if (!richText) return plain(text);

        return richText(text);
    }

    static String presentation(String value) {
        return value == null ? "" : richText(CONTROLS.matcher(value).replaceAll("").strip());
    }

    private static String richText(String text) {
        Matcher matcher = TAG.matcher(text);
        ArrayDeque<String> tags = new ArrayDeque<>();
        StringBuilder safe = new StringBuilder();
        int last = 0;
        while (matcher.find()) {
            appendLiteral(safe, text.substring(last, matcher.start()));
            String tag = matcher.group();
            if (tag.startsWith("</")) {
                String closing = tag.substring(2, tag.length() - 1);
                if (tags.isEmpty() || !tags.pop().equals(closing)) return plain(text);
            } else {
                tags.push(tag.startsWith("<color") ? "color" : tag.substring(1, tag.length() - 1));
            }
            safe.append(tag);
            last = matcher.end();
        }
        if (!tags.isEmpty()) return plain(text);
        appendLiteral(safe, text.substring(last));
        return safe.toString();
    }

    private static void appendLiteral(StringBuilder string, String text) {
        string.append(text.replace('<', '‹').replace('>', '›'));
    }
}
