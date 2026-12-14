package de.omegazirkel.risingworld.advancedchat.chat;

import de.omegazirkel.risingworld.OZAdvancedChat;
import de.omegazirkel.risingworld.advancedchat.PluginSettings;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.bridge.AdvancedChatBridge;
import de.omegazirkel.risingworld.tools.bridge.FactionBridge;
import net.risingworld.api.objects.Player;

final class ChatChannels {
    static final String LOCAL = "local";
    static final String FACTION = "faction";
    private static final String UNAVAILABLE = "";
    private static final String LEGACY_LOCAL = "#%";

    record Selection(String key, String text, boolean remembered) {}

    // Bridge probes may resolve the same input several times before onChat consumes it.
    private final java.util.Map<Player, String> pending = new java.util.HashMap<>();
    private final OZAdvancedChat plugin;
    private final PluginSettings settings;
    private final I18n i18n;
    private final FactionBridge factions;
    private final InGameChat display;

    ChatChannels(OZAdvancedChat plugin, PluginSettings settings, I18n i18n, InGameChat display) {
        this.plugin = plugin;
        this.settings = settings;
        this.i18n = i18n;
        this.factions = new FactionBridge(plugin);
        this.display = display;
    }

    void choose(Player player, String key, boolean remember) {
        if (remember) {
            ChatChannelPreferences.select(player, key);
            pending.remove(player);
        } else {
            pending.put(player, key);
        }
    }

    boolean hasPending(Player player) {
        return pending.containsKey(player);
    }

    void clearPending(Player player) {
        pending.remove(player);
    }

    void clearPending() {
        pending.clear();
    }

    String selected(Player player) {
        String next = pending.get(player);
        return next == null ? ChatChannelPreferences.selected(player) : next;
    }

    boolean hasFaction(Player player) {
        Integer id = factions.factionIdForPlayer(player.getDbID());
        return id != null && id > 0;
    }

    Selection select(Player player, String raw) {
        String plain = ChatText.plain(raw);
        if (plain.startsWith(LEGACY_LOCAL)
                && (settings.chatPriority || plugin.getPluginByName("OZ - Global Intercom") != null)) {
            if (settings.chatPriority || !PublicChatRouting.discordRoutesNative(plugin)) {
                return new Selection(LOCAL, withoutPrefix(raw, LEGACY_LOCAL), false);
            }
            return null;
        }
        String integration = AdvancedChatBridge.reservedPrefix(plain);
        String local = settings.chatPrefixes().get(LOCAL);
        String faction = settings.chatPrefixes().get(FACTION);
        String prefix = longestPrefix(plain, local, faction, integration);
        if (prefix != null) {
            String key;
            if (prefix.equals(local)) key = LOCAL;
            else if (prefix.equals(faction)) key = FACTION;
            else {
                var channel = AdvancedChatBridge.match(plain);
                key = channel != null ? channel.key() : settings.chatPrefixes().entrySet().stream()
                        .filter(entry -> entry.getValue().equals(prefix))
                        .map(java.util.Map.Entry::getKey).findFirst().orElse(UNAVAILABLE);
            }
            return new Selection(key, withoutPrefix(raw, prefix), false);
        }
        // Explicit standalone Intercom traffic still belongs to its existing listener.
        if (plain.startsWith("#")) {
            if (settings.chatPriority) return new Selection(UNAVAILABLE, "", false);
            if (plugin.getPluginByName("OZ - Global Intercom") != null) return null;
        }
        String saved = selected(player);
        return saved.isEmpty() ? null : new Selection(saved, raw, true);
    }

    static String longestPrefix(String message, String... prefixes) {
        String result = null;
        for (String prefix : prefixes) {
            if (prefix != null && message.startsWith(prefix)
                    && (result == null || prefix.length() > result.length())) {
                result = prefix;
            }
        }
        return result;
    }

    static String withoutPrefix(String raw, String prefix) {
        String input = raw.stripLeading();
        if (!input.startsWith(prefix)) input = ChatText.plain(raw);
        return input.substring(prefix.length()).stripLeading();
    }

    void deliver(Player player, Selection selection) {
        if (selection.key().equals(FACTION)) {
            sendToFaction(player, selection);
            return;
        }
        var channel = AdvancedChatBridge.channel(selection.key());
        if (channel == null) {
            if (!selection.remembered()) AdvancedChatBridge.reportUnknownPrefix();
            unavailable(player, selection, "tc.channel.unavailable");
            return;
        }
        // The integration validates access and owns the outgoing transport.
        boolean accepted;
        try {
            accepted = channel.outgoing().test(player, selection.text());
        } catch (RuntimeException | LinkageError failure) {
            OZAdvancedChat.logger().warn("Chat integration callback failed for " + channel.key());
            accepted = false;
        }
        if (accepted) {
            remember(player, rememberedKey(selection.key()));
        } else {
            unavailable(player, selection, "tc.channel.rejected");
        }
    }

    private void sendToFaction(Player player, Selection selection) {
        Integer faction = factions.factionIdForPlayer(player.getDbID());
        if (faction == null || faction <= 0) {
            unavailable(player, selection, "tc.channel.faction_required");
            return;
        }
        String text = selection.text();
        if (!text.isBlank()) {
            String content = ChatText.content(text, PublicChatRouting.canUseRichText(player));
            if (content == null) {
                player.sendTextMessage(i18n.get("tc.chat.invalid", player));
                return;
            }
            display.deliver(ChatIdentity.of(player), content, settings.factionChatColor,
                    settings.factionOriginIndicator, recipient ->
                            faction.equals(factions.factionIdForPlayer(recipient.getDbID())));
        }
        remember(player, FACTION);
    }

    private void unavailable(Player player, Selection selection, String key) {
        player.sendTextMessage(i18n.get(key, player));
        // Explicit failures leave unrelated selections intact.
        try {
            if (!selection.remembered() && (selection.key().isEmpty()
                    || !rememberedKey(selection.key()).equals(ChatChannelPreferences.selected(player)))) return;
            ChatChannelPreferences.select(player, LOCAL);
            player.sendTextMessage(i18n.get("tc.channel.reset", player));
        } catch (RuntimeException failure) {
            preferenceFailure(player);
        }
    }

    void remember(Player player, String channel) {
        try {
            ChatChannelPreferences.select(player, channel);
        } catch (RuntimeException failure) {
            preferenceFailure(player);
        }
    }

    private void preferenceFailure(Player player) {
        player.sendTextMessage(i18n.get("tc.channel.settings_unavailable", player));
        OZAdvancedChat.logger().warn("Could not save Advanced Chat channel selection");
    }

    static String rememberedKey(String key) {
        return key.equals("gi-select") ? "gi" : key;
    }
}
