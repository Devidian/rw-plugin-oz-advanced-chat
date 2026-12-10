package de.omegazirkel.risingworld;

import java.nio.file.Path;

import de.omegazirkel.risingworld.advancedchat.runtime.AdvancedChatPluginRuntime;
import de.omegazirkel.risingworld.tools.FileChangeListener;
import de.omegazirkel.risingworld.tools.OZLogger;
import net.risingworld.api.Plugin;
import net.risingworld.api.events.EventMethod;
import net.risingworld.api.events.Listener;
import net.risingworld.api.events.player.PlayerCommandEvent;
import net.risingworld.api.events.player.PlayerChatEvent;
import net.risingworld.api.events.player.PlayerDisconnectEvent;
import net.risingworld.api.events.player.PlayerSpawnEvent;

/**
 * Rising World entry point. This is intentionally the plugin's only event
 * listener; all runtime and feature logic is delegated below {@code advancedchat}.
 */
public class OZAdvancedChat extends Plugin implements Listener, FileChangeListener {
    private static final String LOGGER_NAME = "OZAdvancedChat";

    private AdvancedChatPluginRuntime runtime;

    public static OZLogger logger() {
        return OZLogger.getInstance(LOGGER_NAME);
    }

    @Override
    public void onEnable() {
        runtime = new AdvancedChatPluginRuntime(this);
        runtime.enable();
        registerEventListener(this);
    }

    @Override
    public void onDisable() {
        if (runtime != null) {
            runtime.disable();
        }
    }

    @Override
    public void onSettingsChanged(Path settingsPath) {
        runtime.reloadSettings(settingsPath);
    }

    @EventMethod
    public void onPlayerCommand(PlayerCommandEvent event) {
        runtime.events().onPlayerCommand(event);
    }

    @EventMethod
    public void onPlayerSpawnEvent(PlayerSpawnEvent event) {
        runtime.onPlayerSpawn(event);
    }
    @EventMethod
    public void onPlayerChat(PlayerChatEvent event) {
        runtime.chat().onChat(event);
    }

    @EventMethod
    public void onPlayerDisconnect(PlayerDisconnectEvent event) {
        runtime.chat().onDisconnect(event.getPlayer());
    }
}
