package de.omegazirkel.risingworld.advancedchat.runtime;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import de.omegazirkel.risingworld.OZAdvancedChat;
import de.omegazirkel.risingworld.advancedchat.PluginGUI;
import de.omegazirkel.risingworld.advancedchat.chat.AdvancedChatService;
import net.risingworld.api.events.player.PlayerSpawnEvent;
import de.omegazirkel.risingworld.advancedchat.PluginSettings;
import de.omegazirkel.risingworld.advancedchat.ui.AdvancedChatPlayerPluginData;
import de.omegazirkel.risingworld.advancedchat.ui.AdvancedChatPlayerPluginSettings;
import de.omegazirkel.risingworld.advancedchat.ui.AdvancedChatPluginInfoStatusProvider;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.settings.PlayerPluginAdminSettings;
import de.omegazirkel.risingworld.tools.ui.InventoryOverlayButtons;
import de.omegazirkel.risingworld.tools.ui.MenuItem;
import de.omegazirkel.risingworld.tools.ui.PlayerPluginSettingsOverlay;
import de.omegazirkel.risingworld.tools.ui.PluginInfoStatusProviders;
import de.omegazirkel.risingworld.tools.ui.PluginMenuManager;
import de.omegazirkel.risingworld.tools.ui.PluginShortcutVisibility;
import de.omegazirkel.risingworld.tools.ui.SharedIndicatorProvider;
import de.omegazirkel.risingworld.tools.ui.SharedIndicators;
import net.risingworld.api.objects.Player;

public final class AdvancedChatPluginRuntime {
    public static final String COMMAND = "ac";

    private final OZAdvancedChat plugin;
    private final String pluginName;
    private final PluginSettings settings;
    private final I18n i18n;
    private final PluginGUI gui;
    private final AdvancedChatPlayerEventHandler events;
    private final AdvancedChatService chat;
    private final List<Runnable> uiRegistrations = new ArrayList<>();

    public AdvancedChatPluginRuntime(OZAdvancedChat plugin) {
        this.plugin = plugin;
        pluginName = plugin.getDescription("name");
        settings = PluginSettings.getInstance(plugin);
        i18n = I18n.getInstance(plugin);
        gui = PluginGUI.getInstance(plugin);
        chat = new AdvancedChatService(plugin, settings, i18n);
        events = new AdvancedChatPlayerEventHandler(plugin, pluginName, settings, i18n, gui, chat);
    }

    public void enable() {
        settings.initSettings();
        chat.enable();
        uiRegistrations.add(PluginMenuManager.registerScopedPluginMenu(
                new MenuItem(pluginName, "oz-advanced-chat", i18n.get("tc.chat.title"), gui::openMainMenu)));
        PluginShortcutVisibility.register(pluginName, player -> AdvancedChatPlayerPluginSettings.shortcutVisible(pluginName, player));
        InventoryOverlayButtons.registerButton(pluginName, i18n.get("tc.chat.title"), "oz-advanced-chat",
                event -> gui.openMainMenu(event.getPlayer()));
        SharedIndicators.registerProvider(pluginName, new SharedIndicatorProvider() {
            @Override
            public boolean showIndicator(Player player) {
                return false;
            }

            @Override
            public String getIcon(Player player) {
                return "oz-advanced-chat";
            }
        });
        String version = plugin.getDescription("version");
        PluginInfoStatusProviders.registerProvider(new AdvancedChatPluginInfoStatusProvider(pluginName, version, COMMAND, chat::status));
        uiRegistrations.add(PlayerPluginSettingsOverlay.registerScopedPlayerPluginSettings(
                new AdvancedChatPlayerPluginSettings(pluginName, version, chat::setLegendVisible)));
        uiRegistrations.add(PlayerPluginSettingsOverlay.registerScopedPlayerPluginData(
                new AdvancedChatPlayerPluginData(pluginName, version)));
        uiRegistrations.add(PlayerPluginSettingsOverlay.registerScopedPlayerPluginAdminSettings(
                new PlayerPluginAdminSettings(pluginName, version, settings::adminSettingsEntries, () -> {
                    settings.initSettings();
                    chat.configureRouting();
                    chat.reconcile();
                })));
        OZAdvancedChat.logger().info("✅ " + plugin.getName() + " Plugin is enabled version:" + version);
    }

    public void disable() {
        chat.disable();
        PluginInfoStatusProviders.unregisterProvider(pluginName);
        uiRegistrations.forEach(Runnable::run);
        uiRegistrations.clear();
        InventoryOverlayButtons.unregisterButtons(pluginName);
        PluginShortcutVisibility.unregister(pluginName);
        SharedIndicators.unregisterProvider(pluginName);
        PluginInfoStatusProviders.unregisterProvider(pluginName);
    }

    public void reloadSettings(Path settingsPath) {
        settings.initSettings(settingsPath.toString());
        chat.configureRouting();
        chat.reconcile();
    }

    public AdvancedChatService chat() {
        return chat;
    }

    public void onPlayerSpawn(PlayerSpawnEvent event) {
        events.onPlayerSpawn(event);
        chat.onSpawn(event.getPlayer());
    }

    public AdvancedChatPlayerEventHandler events() {
        return events;
    }
}
