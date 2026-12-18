package de.omegazirkel.risingworld.advancedchat.chat;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.google.gson.JsonObject;

import de.omegazirkel.risingworld.OZTools;
import de.omegazirkel.risingworld.tools.ToolsPlayerPreferences;
import de.omegazirkel.risingworld.tools.db.ReadOnlyWorldDatabase;
import net.risingworld.api.database.WorldDatabase;
import net.risingworld.api.objects.Player;

record ChatIdentity(int playerId, String characterName, String group, String language) {
    static ChatIdentity of(Player player) {
        return new ChatIdentity(player.getDbID(), ChatText.identity(player.getName()),
                ChatText.identity(player.getPermissionGroup()), OZTools.getPlayerLanguage(player));
    }

    static ChatIdentity lookup(WorldDatabase database, String steamId) throws SQLException {
        if (database == null || !steamId.matches("[0-9]{17}")) return null;
        String query = "SELECT id, name, permissiongroup FROM player WHERE uid = '" + steamId + "'";
        try (ResultSet result = database.executeQuery(query)) {
            return read(result);
        } catch (UnsupportedOperationException ex) {
            try (var connection = ReadOnlyWorldDatabase.open(database.getPath());
                    var statement = connection.createStatement();
                    var result = statement.executeQuery(query)) {
                return read(result);
            }
        }
    }

    private static ChatIdentity read(ResultSet result) throws SQLException {
        if (!result.next()) return null;
        int playerId = result.getInt("id");
        String name = ChatText.identity(result.getString("name"));
        String group = ChatText.identity(result.getString("permissiongroup"));
        if (result.next() || playerId <= 0 || name.isBlank()) return null;
        var settings = OZTools.playerSettings();
        String language = "und";
        if (settings != null && ToolsPlayerPreferences.LANGUAGE_SOURCE_CUSTOM.equals(
                settings.getString(playerId, ToolsPlayerPreferences.LANGUAGE_SOURCE).orElse(""))) {
            language = ToolsPlayerPreferences.normalizeLanguageCode(
                    settings.getString(playerId, ToolsPlayerPreferences.CUSTOM_LANGUAGE).orElse("und"));
        }
        return new ChatIdentity(playerId, name, group, language);
    }

    ChatIdentity forManager(boolean shareChatProfile) {
        return shareChatProfile ? this : new ChatIdentity(playerId, characterName, "", "und");
    }

    JsonObject json() {
        JsonObject json = new JsonObject();
        json.addProperty("playerId", playerId);
        json.addProperty("characterName", characterName);
        json.addProperty("group", group);
        json.addProperty("language", language);
        return json;
    }
}
