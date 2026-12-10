package de.omegazirkel.risingworld.advancedchat.ui;

import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.AdvancedButton;
import de.omegazirkel.risingworld.tools.ui.AdvancedButtonFactory;
import de.omegazirkel.risingworld.tools.ui.BasePlayerPluginSettingsPanel;
import de.omegazirkel.risingworld.tools.ui.PlayerPluginSettings;
import de.omegazirkel.risingworld.tools.ui.ToolsPrivacyOverlay;
import net.risingworld.api.objects.Player;
import net.risingworld.api.ui.style.Pivot;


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
                AdvancedButton button = AdvancedButtonFactory.defaultButton(label,
                        event -> ToolsPrivacyOverlay.show(uiPlayer));
                button.setPivot(Pivot.UpperLeft);
                button.setSize(250, 40, false);
                button.setMargin(8);
                flexWrapper.addChild(button);
            }

        };
    }

}
