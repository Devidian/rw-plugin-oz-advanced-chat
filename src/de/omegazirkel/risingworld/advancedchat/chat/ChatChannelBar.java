package de.omegazirkel.risingworld.advancedchat.chat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import de.omegazirkel.risingworld.OZAdvancedChat;
import de.omegazirkel.risingworld.advancedchat.PluginSettings;
import de.omegazirkel.risingworld.tools.ExternalDataConsent;
import de.omegazirkel.risingworld.tools.ExternalDataConsent.Purpose;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.bridge.AdvancedChatBridge;
import de.omegazirkel.risingworld.tools.ui.AdvancedButtonFactory;
import de.omegazirkel.risingworld.tools.ui.OZUIElement;
import net.risingworld.api.objects.Player;
import net.risingworld.api.ui.UILabel;
import net.risingworld.api.ui.UITarget;
import net.risingworld.api.ui.style.Pivot;
import net.risingworld.api.ui.style.TextAnchor;
import net.risingworld.api.ui.style.Unit;

/** Personal chat legend. Never takes cursor ownership or changes native chat focus. */
final class ChatChannelBar {
    record Row(String name, String icon, String hint) {}
    private record View(String heading, String title, String name, String active,
            Map<String, Row> options, String giSelect) {}
    private record Panel(View view, OZUIElement root) {}

    private final Map<Player, Panel> shown = new LinkedHashMap<>();
    private final OZAdvancedChat plugin;
    private final PluginSettings settings;
    private final ChatChannels channels;
    private final I18n i18n;
    private final BooleanSupplier manager;

    ChatChannelBar(OZAdvancedChat plugin, PluginSettings settings, ChatChannels channels, I18n i18n, BooleanSupplier manager) {
        this.plugin = plugin;
        this.settings = settings;
        this.channels = channels;
        this.i18n = i18n;
        this.manager = manager;
    }

    void command(Player player, String command) {
        try {
            boolean visible = switch (command) {
                case "channels on" -> true;
                case "channels off" -> false;
                default -> !ChatChannelPreferences.legendVisible(player);
            };
            setVisible(player, visible);
        } catch (RuntimeException failure) {
            failed(player);
        }
    }

    void setVisible(Player player, boolean visible) {
        try {
            ChatChannelPreferences.setLegendVisible(player, visible);
            if (visible) update(player);
            else hide(player);
        } catch (RuntimeException failure) {
            failed(player);
        }
    }

    void restore(Player player) {
        try {
            if (ChatChannelPreferences.legendVisible(player)) update(player);
        } catch (RuntimeException failure) {
            failed(player);
        }
    }

    void refresh(Player player) {
        if (shown.containsKey(player)) update(player);
    }

    void refresh() {
        for (Player player : List.copyOf(shown.keySet())) update(player);
    }

    void clear() {
        for (Player player : List.copyOf(shown.keySet())) hide(player);
    }

    void hide(Player player) {
        Panel old = shown.remove(player);
        if (old != null && player.isConnected()) player.removeUIElement(old.root());
    }

    private String intercom(Player player) {
        var gi = plugin.getPluginByName("OZ - Global Intercom");
        if (gi == null) return null;
        try {
            Object value = gi.getClass().getMethod("accessibleChatChannel", Player.class).invoke(gi, player);
            return value instanceof String name ? "GI · " + ChatText.identity(name) : null;
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            return null;
        }
    }

    private View view(Player player) {
        Map<String, String> options = new LinkedHashMap<>();
        if (PublicChatRouting.canSend(player)) {
            if (!manager.getAsBoolean() || ExternalDataConsent.isGranted(player, Purpose.ADVANCED_CHAT))
                options.put(ChatChannels.LOCAL, i18n.get("tc.bar.local", player));
            if (channels.hasFaction(player)) options.put(ChatChannels.FACTION, i18n.get("tc.bar.faction", player));
            if (AdvancedChatBridge.active("discord") && ExternalDataConsent.isGranted(player, Purpose.DISCORD))
                options.put("discord", "Discord");
            if (AdvancedChatBridge.active("gi")) {
                options.put("gi", intercomLabel(intercom(player)));
            }
        }
        String key = channels.selected(player);
        String name;
        if (key.isEmpty() && PublicChatRouting.intercomRoutesNative(plugin, player, "")) {
            name = "Global Intercom";
        } else if (key.isEmpty() && !AdvancedChatBridge.active("discord")
                && PublicChatRouting.discordRoutesNative(plugin)) {
            name = "Discord";
        } else {
            if (key.isEmpty()) key = ChatChannels.LOCAL;
            name = options.getOrDefault(key, i18n.get("tc.bar.missing", player));
        }
        String title = i18n.get(channels.hasPending(player) ? "tc.bar.next" : "tc.bar.active", player);
        Map<String, Row> rows = new LinkedHashMap<>();
        options.forEach((channel, label) -> rows.put(channel, row(settings, channel, label)));
        String giSelect = "";
        if (AdvancedChatBridge.active("gi-select")) {
            giSelect = selectionHint(settings, i18n.get("tc.bar.channel", player));
        }
        return new View(i18n.get("tc.bar.heading", player), title + " · " + name, name, key,
                rows, giSelect);
    }

    // A personal channel name is optional. GI validates access when sending.
    static String intercomLabel(String name) {
        return name == null || name.isBlank() ? "Global Intercom" : name;
    }

    static String selectionHint(PluginSettings settings, String channel) {
        return settings.chatPrefixes().get("gi-select") + channel;
    }

    static Row row(PluginSettings settings, String key, String name) {
        String prefix = settings.chatPrefixes().get(key);
        String icon = switch (key) {
            case ChatChannels.LOCAL -> settings.gameOriginIndicator;
            case ChatChannels.FACTION -> settings.factionOriginIndicator;
            case "discord" -> settings.discordOriginIndicator;
            case "gi" -> settings.intercomOriginIndicator;
            default -> prefix;
        };
        icon = ChatText.identity(icon);
        return new Row(name, icon.isBlank() ? prefix : icon, prefix + "text");
    }

    private void update(Player player) {
        try {
            if (!player.isConnected()) {
                hide(player);
                return;
            }
            View view = view(player);
            Panel old = shown.get(player);
            if (old != null && view.equals(old.view())) return;
            OZUIElement root = render(player, view);
            hide(player);
            player.addUIElement(root, UITarget.ChatInput);
            shown.put(player, new Panel(view, root));
        } catch (RuntimeException | LinkageError failure) {
            failed(player);
        }
    }

    private void choose(Player player, OZUIElement root, String key) {
        Panel panel = shown.get(player);
        if (panel == null || panel.root() != root || !player.isConnected()) return;
        try {
            if (panel.view().equals(view(player))) {
                channels.choose(player, key, ChatChannelPreferences.enabled(player));
            }
            update(player);
        } catch (RuntimeException | LinkageError failure) {
            failed(player);
        }
    }

    private void failed(Player player) {
        hide(player);
        OZAdvancedChat.logger().warn("Could not update chat channel bar");
        if (player.isConnected()) player.sendTextMessage(i18n.get("tc.channel.settings_unavailable", player));
    }

    private OZUIElement render(Player player, View view) {
        OZUIElement root = new OZUIElement();
        root.setAbsolute();
        root.setPivot(Pivot.UpperLeft);
        root.style.left.set(0, Unit.Pixel);
        root.style.top.set(100, Unit.Percent);
        root.style.marginTop.set(6, Unit.Pixel);
        int length = view.options().values().stream().mapToInt(row -> row.hint().length()).max().orElse(5);
        length = Math.max(length, view.giSelect().length());
        int width = 104 + Math.max(0, length - 7) * 12;
        boolean showStatus = !view.options().containsKey(view.active());
        root.setSize(width, 28 + 42 * view.options().size() + (showStatus ? 36 : 0), false);
        root.setBackgroundColor(0x171510DD);
        root.setTextTooltip(view.title());
        root.addChild(label(view.heading(), 5, 0, width - 10, 26, false));
        int y = 28;
        if (showStatus) {
            root.addChild(label(view.name(), 4, y, width - 8, 36, false));
            y += 36;
        }
        for (var entry : view.options().entrySet()) {
            String key = entry.getKey();
            Row row = entry.getValue();
            boolean gi = key.equals("gi");
            boolean active = key.equals(view.active());
            var button = AdvancedButtonFactory.defaultButton(row.icon(), event -> {
                if (event.getPlayer() == player) choose(player, root, key);
            });
            button.setAbsolute();
            button.setPivot(Pivot.UpperLeft);
            button.setPosition(4, y, false);
            button.setSize(34, 36, false);
            button.setTextTooltip(active ? view.title() : row.name());
            if (active) {
                button.setBorderColor(0xFFD05AFF);
                button.setBackgroundColor(0x71551FFF);
            }
            root.addChild(button);
            boolean twoLines = gi && !view.giSelect().isEmpty();
            root.addChild(label(row.hint(), 42, y, width - 43, twoLines ? 18 : 36, active));
            if (twoLines) root.addChild(label(view.giSelect(), 42, y + 18, width - 43, 18, false));
            y += 42;
        }
        return root;
    }

    private static UILabel label(String text, int x, int y, int width, int height, boolean active) {
        UILabel label = new UILabel(text);
        label.setPivot(Pivot.UpperLeft);
        label.setPosition(x, y, false);
        label.setSize(width, height, false);
        label.setTextAlign(TextAnchor.MiddleLeft);
        label.setFontSize(13);
        label.setFontColor(active ? 0xFFD05AFF : 0xFFFFFFFF);
        return label;
    }
}
