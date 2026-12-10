package de.omegazirkel.risingworld.advancedchat.ui;

import de.omegazirkel.risingworld.advancedchat.PluginSettings;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.PluginInfoStatusProvider;
import net.risingworld.api.objects.Player;

public class AdvancedChatPluginInfoStatusProvider implements PluginInfoStatusProvider {
    private final String pluginName;
    private final String version;
    private final String command;
    private final java.util.function.Supplier<String> chatStatus;

    public AdvancedChatPluginInfoStatusProvider(String pluginName, String version, String command, java.util.function.Supplier<String> chatStatus) {
        this.pluginName = pluginName;
        this.version = version;
        this.command = command;
        this.chatStatus = chatStatus;
    }

    @Override
    public String getPluginName() {
        return pluginName;
    }

    @Override
    public String getInfo(Player player) {
        return t().get("tc.advancedchat.info.panel.info", player)
                .replace("PH_PLUGIN_NAME", pluginName)
                .replace("PH_PLUGIN_VERSION", version)
                .replace("PH_PLUGIN_CMD", command);
    }

    @Override
    public String getStatus(Player player) {
        PluginSettings settings = PluginSettings.getInstance();
        return t().get("tc.advancedchat.info.panel.status", player)
                .replace("PH_PLUGIN_NAME", pluginName)
                .replace("PH_WELCOME_MESSAGE", String.valueOf(settings.enableWelcomeMessage))
                .replace("PH_CHAT_STATUS", t().get("tc.chat.status." + chatStatus.get(), player));
    }

    private I18n t() {
        return I18n.getInstance(pluginName);
    }
}
