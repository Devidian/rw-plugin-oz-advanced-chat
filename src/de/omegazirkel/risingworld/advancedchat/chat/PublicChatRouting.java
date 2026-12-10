package de.omegazirkel.risingworld.advancedchat.chat;

import net.risingworld.api.Plugin;
import net.risingworld.api.Server;
import net.risingworld.api.objects.Player;

final class PublicChatRouting {
    enum DiscordOwnership { AVAILABLE, CONFLICT }

    private PublicChatRouting() { }

    static DiscordOwnership discordOwnership(Plugin plugin) {
        Plugin discord = plugin.getPluginByName("OZ - Discord Connect");
        if (discord == null) return DiscordOwnership.AVAILABLE;
        try {
            Object state = discord.getClass().getMethod("getDiscordBotIntegrationState").invoke(discord);
            return "inactive".equals(state) ? DiscordOwnership.AVAILABLE : DiscordOwnership.CONFLICT;
        } catch (ReflectiveOperationException | LinkageError ex) {
            return DiscordOwnership.CONFLICT;
        }
    }

    static boolean serverChatEnabled() {
        return !"false".equalsIgnoreCase(Server.getOption("Settings_ChatEnabled"));
    }

    static boolean canSend(Player player) {
        return player != null && player.isConnected() && serverChatEnabled() &&
                Boolean.TRUE.equals(player.getPermissionValue("info_chat", true));
    }

    static boolean canUseRichText(Player player) {
        return Boolean.TRUE.equals(player.getPermissionValue("info_chatrichtext", true));
    }

    static String publicMessage(Plugin plugin, Player player, String message) {
        Plugin intercom = plugin.getPluginByName("OZ - Global Intercom");
        if (intercom == null) return message;
        String plain = ChatText.plain(message);
        if (plain.startsWith("#%")) {
            // Keep the native Intercom reset behavior independently of listener order.
            player.deleteAttribute("gilastch");
            return plain.substring(2).stripLeading();
        }
        try {
            Object intercomMessage = intercom.getClass().getMethod("isGIMessage", Player.class, String.class)
                    .invoke(intercom, player, message);
            return Boolean.FALSE.equals(intercomMessage) && !plain.startsWith("#") ? message : null;
        } catch (ReflectiveOperationException | LinkageError ex) {
            return null;
        }
    }
}
