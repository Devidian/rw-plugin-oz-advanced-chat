package de.omegazirkel.risingworld.advancedchat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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
	private static final Map<String, String> DEFAULT_PREFIXES =
			Map.of("local", "!", "faction", "$", "discord", "§", "gi", "#", "gi-select", "##");
	private static final Map<String, String> PREFIX_KEYS =
			Map.of("localPrefix", "local", "factionPrefix", "faction", "discordPrefix", "discord",
					"intercomPrefix", "gi", "intercomSelectPrefix", "gi-select");
	private static final Pattern ROUTING_PREFIX = Pattern.compile("[^\\s\\p{C}<>/]+", Pattern.UNICODE_CHARACTER_CLASS);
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
	public String factionChatColor = "#79CCFF";
	public boolean chatPriority;
	public boolean originIndicators = true;
	public String gameOriginIndicator = "🕹️";
	public String webOriginIndicator = "🌍";
	public String discordOriginIndicator = "📢";
	public String intercomOriginIndicator = "📡";
	public String factionOriginIndicator = "🛜";
	private Map<String, String> chatPrefixes = DEFAULT_PREFIXES;

	public Map<String, String> chatPrefixes() {
		return chatPrefixes;
	}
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
			factionChatColor = readChatColor(settings, defaults, "factionChatColor");
			chatPriority = readBoolean(settings, defaults, "chatPriority", false);
			originIndicators = readBoolean(settings, defaults, "originIndicators", true);
			gameOriginIndicator = readString(settings, defaults, "gameOriginIndicator", "🕹️");
			webOriginIndicator = readString(settings, defaults, "webOriginIndicator", "🌍");
			discordOriginIndicator = readString(settings, defaults, "discordOriginIndicator", "📢");
			intercomOriginIndicator = readString(settings, defaults, "intercomOriginIndicator", "📡");
			factionOriginIndicator = readString(settings, defaults, "factionOriginIndicator", "🛜");
			chatPrefixes = readPrefixes(settings, defaults);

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
				colorEntry("webChatColor", "Web chat color"),
				colorEntry("factionChatColor", "Faction chat color"),
				AdminSettingsEntry.group("chatRouting", "Chat routing", "Chat channels and origin indicators."),
				entry("chatPriority", "Advanced Chat priority", "Route registered integrations through Advanced Chat.",
						AdminSettingsType.BOOLEAN),
				entry("originIndicators", "Show origin indicators", "Show where messages come from.",
						AdminSettingsType.BOOLEAN),
				entry("gameOriginIndicator", "Game origin indicator", "Indicator for game messages in Manager.",
						AdminSettingsType.STRING),
				entry("webOriginIndicator", "Web origin indicator", "Indicator for Manager messages in the game.",
						AdminSettingsType.STRING),
				entry("discordOriginIndicator", "Discord origin indicator", "Indicator for Discord messages in the game.",
						AdminSettingsType.STRING),
				entry("intercomOriginIndicator", "Intercom origin indicator", "Symbol shown beside the Intercom channel name.",
						AdminSettingsType.STRING),
				entry("factionOriginIndicator", "Faction origin indicator", "Indicator for faction messages in the game.",
						AdminSettingsType.STRING),
				prefixEntry("localPrefix", "Local chat prefix"),
				prefixEntry("factionPrefix", "Faction chat prefix"),
				prefixEntry("discordPrefix", "Discord chat prefix"),
				prefixEntry("intercomPrefix", "Intercom chat prefix"),
				prefixEntry("intercomSelectPrefix", "Intercom channel selection prefix"));
	}

	private static String readString(Map<String, String> settings, Map<String, String> defaults,
			String key, String fallback) {
		return settings.getOrDefault(key, defaults.getOrDefault(key, fallback)).strip();
	}

	private static Map<String, String> readPrefixes(Map<String, String> settings, Map<String, String> defaults) {
		Map<String, String> prefixes = new LinkedHashMap<>(DEFAULT_PREFIXES);
		PREFIX_KEYS.forEach((setting, channel) ->
				prefixes.put(channel, readString(settings, defaults, setting, DEFAULT_PREFIXES.get(channel))));
		if (prefixes.values().stream().allMatch(PluginSettings::validPrefix)
				&& Set.copyOf(prefixes.values()).size() == prefixes.size()) {
			return Map.copyOf(prefixes);
		}
		logger().warn("Invalid or duplicate chat routing prefix. Using default prefixes.");
		return DEFAULT_PREFIXES;
	}

	static boolean validPrefix(String prefix) {
		return !prefix.startsWith("#%") && prefix.length() <= 16 && ROUTING_PREFIX.matcher(prefix).matches();
	}

	private AdminSettingsEntry prefixEntry(String key, String label) {
		String channel = PREFIX_KEYS.get(key);
		return new AdminSettingsEntry(key, label, "Use a unique prefix without spaces.",
				chatPrefixes.get(channel), DEFAULT_PREFIXES.get(channel), AdminSettingsType.STRING, false,
				value -> validPrefix(value) && chatPrefixes.entrySet().stream()
						.noneMatch(other -> !other.getKey().equals(channel) && other.getValue().equals(value))
						&& SettingsFileEditor.writeValue(settingsFile, key, value));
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

	public static String normalizeChatColor(String value) {
		if (value == null) return "";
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
				defaultSettings.getOrDefault(key, ""), AdminSettingsType.COLOR, false, value -> {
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
