package de.omegazirkel.risingworld.advancedchat.ui;

import de.omegazirkel.risingworld.tools.ui.BasePlayerPluginSettingsPanel;
import de.omegazirkel.risingworld.tools.ui.PlayerPluginSettings;
import net.risingworld.api.objects.Player;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.AdvancedButtonFactory;
import de.omegazirkel.risingworld.tools.ui.ToolsPrivacyOverlay;


public class AdvancedChatPlayerPluginSettings extends PlayerPluginSettings {

    public AdvancedChatPlayerPluginSettings(String pluginLabel, String pluginVersion) {
        this.pluginLabel = pluginLabel;
        this.pluginVersion = pluginVersion;
    }

    @Override
    public BasePlayerPluginSettingsPanel createPlayerPluginSettingsUIElement(Player uiPlayer) {
        return new BasePlayerPluginSettingsPanel(uiPlayer, pluginLabel) {

            @Override
            protected void redrawContent() {
                flexWrapper.removeAllChilds();
                String label = I18n.getInstance(pluginLabel).get("tc.chat.privacy", uiPlayer);
                flexWrapper.addChild(AdvancedButtonFactory.defaultButton(label,
                        event -> ToolsPrivacyOverlay.show(uiPlayer)));
            }

        };
    }

}
