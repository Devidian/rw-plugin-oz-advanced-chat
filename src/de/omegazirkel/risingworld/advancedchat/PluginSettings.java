package de.omegazirkel.risingworld.advancedchat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import de.omegazirkel.risingworld.OZAdvancedChat;
import de.omegazirkel.risingworld.tools.OZLogger;
import de.omegazirkel.risingworld.tools.settings.AdminSettingsEntry;
import de.omegazirkel.risingworld.tools.settings.AdminSettingsType;
import de.omegazirkel.risingworld.tools.settings.JsonSettingsFile;
import de.omegazirkel.risingworld.tools.settings.SettingsFileEditor;
import net.risingworld.api.World;

public class PluginSettings {
	private static final Pattern CHAT_COLOR = Pattern.compile("#?([0-9a-fA-F]{3}|[0-9a-fA-F]{6})");
	private static PluginSettings instance = null;

	private static OZAdvancedChat plugin;

	private static OZLogger logger() {
		return OZAdvancedChat.logger();
	}

	// Settings
	public boolean enabled;
	public boolean formatChat = true;
	public boolean languagePrefix = true;
	public boolean groupPrefix;
	public String gameChatColor = "";
	public String webChatColor = "";
	public boolean enableWelcomeMessage = false;
	private Path settingsFile;
	private java.util.Map<String, String> currentSettings = new LinkedHashMap<>();
	private java.util.Map<String, String> defaultSettings = new LinkedHashMap<>();

	// END Settings

	public static PluginSettings getInstance(OZAdvancedChat p) {
		plugin = p;
		return getInstance();
	}

	public static PluginSettings getInstance() {

		if (instance == null) {
			instance = new PluginSettings();
		}
		return instance;
	}

	private PluginSettings() {
	}

	public void initSettings() {
		Path pluginPath = Path.of(plugin.getPath() != null ? plugin.getPath() : ".");
		initSettings(pluginPath.resolve("settings." + safeWorldName() + ".json").toString());
	}

	public void initSettings(String filePath) {
		settingsFile = Path.of(filePath);
		Path defaultSettingsFile = settingsFile.resolveSibling("settings.default.json");
		try {
			JsonSettingsFile.prepareWorldSettings(settingsFile);
			java.util.Map<String, String> settings = JsonSettingsFile.loadFlat(settingsFile);
			java.util.Map<String, String> defaults = JsonSettingsFile.loadFlat(defaultSettingsFile);

			enabled = readBoolean(settings, defaults, "enabled", false);
			formatChat = readBoolean(settings, defaults, "formatChat", true);
			languagePrefix = readBoolean(settings, defaults, "languagePrefix", true);
			groupPrefix = readBoolean(settings, defaults, "groupPrefix", false);
			gameChatColor = readChatColor(settings, defaults, "gameChatColor");
			webChatColor = readChatColor(settings, defaults, "webChatColor");

			// motd settings
			enableWelcomeMessage = settings.getOrDefault("enableWelcomeMessage",
					defaults.getOrDefault("enableWelcomeMessage", "false")).contentEquals("true");

			logger().info(plugin.getName() + " Plugin settings loaded");
			logger().info("Sending welcome message on login is: " + String.valueOf(enableWelcomeMessage));
			currentSettings = settings;
			defaultSettings = defaults;

		} catch (IOException ex) {
			enabled = false;
			logger().error("IOException on initSettings: " + ex.getMessage());
			ex.printStackTrace();
		} catch (NumberFormatException ex) {
			logger().error("NumberFormatException on initSettings: " + ex.getMessage());
			ex.printStackTrace();
		}
	}

	public List<AdminSettingsEntry> adminSettingsEntries() {
		return Arrays.asList(
				AdminSettingsEntry.group("playerMessages", "Player messages",
						"Messages sent directly to players by this plugin."),
				entry("enableWelcomeMessage", "Welcome message",
						"If true, this plugin sends a welcome message when a player joins.",
						AdminSettingsType.BOOLEAN),
				AdminSettingsEntry.group("chat", "Public chat", "Manager chat and in-game formatting."),
				entry("enabled", "Enable chat", "Enables public chat with Manager.", AdminSettingsType.BOOLEAN),
				entry("formatChat", "Format chat", "Enable optional prefixes.", AdminSettingsType.BOOLEAN),
				entry("languagePrefix", "Language prefix", "Show the sender’s language.", AdminSettingsType.BOOLEAN),
				entry("groupPrefix", "Group prefix", "Show the sender’s group.", AdminSettingsType.BOOLEAN),
				colorEntry("gameChatColor", "Game chat color"),
				colorEntry("webChatColor", "Web chat color"));
	}

	private static boolean readBoolean(java.util.Map<String, String> settings,
			java.util.Map<String, String> defaults, String key, boolean fallback) {
		return Boolean.parseBoolean(settings.getOrDefault(key, defaults.getOrDefault(key, String.valueOf(fallback))));
	}

	private static String readChatColor(java.util.Map<String, String> settings,
			java.util.Map<String, String> defaults, String key) {
		String color = normalizeChatColor(settings.getOrDefault(key, defaults.getOrDefault(key, "")));
		if (color != null) return color;
		logger().warn("Invalid chat color in setting " + key + "; keeping the standard chat color");
		return "";
	}

	static String normalizeChatColor(String value) {
		String input = value.strip();
		if (input.isEmpty()) return "";
		var match = CHAT_COLOR.matcher(input);
		if (!match.matches()) return null;

		String hex = match.group(1).toUpperCase(Locale.ROOT);
		if (hex.length() == 3) {
			return "#" + hex.substring(0, 1).repeat(2) + hex.substring(1, 2).repeat(2) + hex.substring(2).repeat(2);
		}
		return "#" + hex;
	}

	private AdminSettingsEntry colorEntry(String key, String label) {
		return new AdminSettingsEntry(key, label, "Hex color (#RRGGBB or #RGB). Leave empty for the standard color.",
				currentSettings.getOrDefault(key, defaultSettings.getOrDefault(key, "")),
				defaultSettings.getOrDefault(key, ""), AdminSettingsType.STRING, false, value -> {
					String color = normalizeChatColor(value);
					return color != null && SettingsFileEditor.writeValue(settingsFile, key, color);
				});
	}

	private AdminSettingsEntry entry(String key, String label, String description, AdminSettingsType type) {
		return new AdminSettingsEntry(
				key,
				label,
				description,
				currentSettings.getOrDefault(key, defaultSettings.getOrDefault(key, "")),
				defaultSettings.getOrDefault(key, ""),
				type,
				false,
				value -> SettingsFileEditor.writeValue(settingsFile, key, value));
	}

	private static String safeWorldName() {
		String world;
		try {
			world = World.getName();
		} catch (LinkageError ex) {
			world = "default";
		}
		return (world == null || world.isBlank() ? "default" : world).replaceAll("[^A-Za-z0-9._-]", "_");
	}
}
