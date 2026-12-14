package de.omegazirkel.risingworld.advancedchat.ui;

import java.util.function.BiConsumer;

import de.omegazirkel.risingworld.advancedchat.chat.ChatChannelPreferences;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.BasePlayerPluginSettingsPanel;
import de.omegazirkel.risingworld.tools.ui.PlayerPluginSettings;
import de.omegazirkel.risingworld.tools.ui.OZUIElement;
import net.risingworld.api.objects.Player;


public class AdvancedChatPlayerPluginSettings extends PlayerPluginSettings {

    private final BiConsumer<Player, Boolean> setLegendVisible;

    public AdvancedChatPlayerPluginSettings(String pluginLabel, String pluginVersion,
            BiConsumer<Player, Boolean> setLegendVisible) {
        this.setLegendVisible = setLegendVisible;
        this.pluginLabel = pluginLabel;
        this.pluginVersion = pluginVersion;
    }

    @Override
    public BasePlayerPluginSettingsPanel createPlayerPluginSettingsUIElement(Player uiPlayer) {
        return new BasePlayerPluginSettingsPanel(uiPlayer, pluginLabel) {

            @Override
            protected void redrawContent() {
                flexWrapper.removeAllChilds();
                I18n i18n = I18n.getInstance(pluginLabel);
                OZUIElement preference = defaultSettingsContainer();
                preference.addChild(defaultSettingsLabel(i18n.get("tc.channel.remember", uiPlayer)));
                boolean remember = ChatChannelPreferences.enabled(uiPlayer);
                preference.addChild(switchButtons(uiPlayer, remember, event -> {
                    ChatChannelPreferences.setEnabled(uiPlayer, !remember);
                    redrawContent();
                }));
                flexWrapper.addChild(preference);

                OZUIElement legend = defaultSettingsContainer();
                legend.addChild(defaultSettingsLabel(i18n.get("tc.bar.show", uiPlayer)));
                boolean visible = ChatChannelPreferences.legendVisible(uiPlayer);
                legend.addChild(switchButtons(uiPlayer, visible, event -> {
                    setLegendVisible.accept(uiPlayer, !visible);
                    redrawContent();
                }));
                flexWrapper.addChild(legend);
            }

        };
    }

}
