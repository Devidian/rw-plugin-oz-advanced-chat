package de.omegazirkel.risingworld.advancedchat.chat;

import java.util.function.Predicate;

import de.omegazirkel.risingworld.advancedchat.PluginSettings;
import de.omegazirkel.risingworld.tools.Colors;
import de.omegazirkel.risingworld.tools.bridge.AdvancedChatBridge;
import net.risingworld.api.Server;
import net.risingworld.api.objects.Player;

final class InGameChat {
    private final PluginSettings settings;

    InGameChat(PluginSettings settings) {
        this.settings = settings;
    }

    void render(AdvancedChatBridge.Message message) {
        String text = ChatText.presentation(message.text());
        if (text.isBlank()) return;
        String color = PluginSettings.normalizeChatColor(message.color());
        if (message.gameSender() != null) {
            deliver(ChatIdentity.of(message.gameSender()), text, color, message.indicator(), message.audience());
        } else {
            deliver(ChatText.identity(message.sender()), text, color, message.indicator(), message.audience());
        }
    }

    void deliver(ChatIdentity sender, String text, String color, String indicator, Predicate<Player> audience) {
        deliver(displayName(sender), text, color, indicator, audience);
    }

    String displayName(ChatIdentity sender) {
        StringBuilder name = new StringBuilder();
        if (settings.formatChat && settings.languagePrefix && !sender.language().isBlank()) {
            name.append('[').append(sender.language()).append("] ");
        }
        if (settings.formatChat && settings.groupPrefix && !sender.group().isBlank()) {
            name.append('[').append(sender.group()).append("] ");
        }
        name.append(sender.characterName());
        return name.toString();
    }

    String indicator(String value) {
        if (!settings.originIndicators) return "";
        String clean = ChatText.identity(value).replaceAll("[\\p{Zl}\\p{Zp}]", "").strip();
        int length = clean.codePointCount(0, clean.length());
        return clean.substring(0, clean.offsetByCodePoints(0, Math.min(32, length)));
    }

    private void deliver(String sender, String text, String color, String indicator, Predicate<Player> audience) {
        String origin = indicator(indicator);
        String header = (origin.isEmpty() ? "" : origin + " ") + sender;
        String tag = color == null || color.isEmpty() ? "" : "<color=" + color + ">";
        String line = Colors.chatLine(tag, header, text);
        for (Player recipient : Server.getAllPlayers()) {
            if (recipient.isConnected() && audience.test(recipient)) recipient.sendTextMessage(line);
        }
    }
}
