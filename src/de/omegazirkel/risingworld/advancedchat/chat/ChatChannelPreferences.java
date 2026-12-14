package de.omegazirkel.risingworld.advancedchat.chat;

import de.omegazirkel.risingworld.OZTools;
import de.omegazirkel.risingworld.tools.PlayerSettings;
import net.risingworld.api.objects.Player;

/** World-scoped player choices use stable channel keys, independent of configured prefixes. */
public final class ChatChannelPreferences {
    private static final String LEGEND = "oz.advancedchat.showLegend";
    private static final String REMEMBER = "oz.advancedchat.rememberChannel";
    private static final String SELECTED = "oz.advancedchat.lastChannel";

    private ChatChannelPreferences() {}

    public static boolean legendVisible(Player player) {
        return storage().getBoolean(player.getDbID(), LEGEND).orElse(false);
    }

    static void setLegendVisible(Player player, boolean visible) {
        storage().setBoolean(player.getDbID(), LEGEND, visible);
    }

    public static boolean enabled(Player player) {
        return storage().getBoolean(player.getDbID(), REMEMBER).orElse(false);
    }

    public static void setEnabled(Player player, boolean enabled) {
        PlayerSettings settings = storage();
        if (!enabled) settings.setString(player.getDbID(), SELECTED, "");
        settings.setBoolean(player.getDbID(), REMEMBER, enabled);
    }

    static String selected(Player player) {
        return enabled(player) ? storage().getString(player.getDbID(), SELECTED).orElse("") : "";
    }

    static void select(Player player, String channel) {
        if (enabled(player)) storage().setString(player.getDbID(), SELECTED, channel);
    }

    private static PlayerSettings storage() {
        PlayerSettings settings = OZTools.playerSettings();
        if (settings == null) throw new IllegalStateException("Player settings unavailable");
        return settings;
    }
}
