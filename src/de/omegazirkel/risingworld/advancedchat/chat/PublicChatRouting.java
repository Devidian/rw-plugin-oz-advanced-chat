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

    static boolean discordRoutesNative(Plugin plugin) {
        Plugin discord = plugin.getPluginByName("OZ - Discord Connect");
        if (discord == null) return false;
        try {
            return Boolean.TRUE.equals(discord.getClass().getMethod("isChatRoutingAvailable").invoke(discord));
        } catch (ReflectiveOperationException | LinkageError ex) {
            return discordOwnership(plugin) == DiscordOwnership.CONFLICT;
        }
    }

    static boolean intercomRoutesNative(Plugin plugin, Player player, String message) {
        Plugin intercom = plugin.getPluginByName("OZ - Global Intercom");
        if (intercom == null) return false;
        try {
            return Boolean.TRUE.equals(intercom.getClass().getMethod("isGIMessage", Player.class, String.class)
                    .invoke(intercom, player, message));
        } catch (ReflectiveOperationException | LinkageError ex) {
            return ChatText.plain(message).startsWith("#") || player.hasAttribute("gilastch");
        }
    }
}
