package de.omegazirkel.risingworld.advancedchat.chat;

import java.sql.SQLException;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import de.omegazirkel.risingworld.OZAdvancedChat;
import de.omegazirkel.risingworld.OZTools;
import de.omegazirkel.risingworld.advancedchat.PluginSettings;
import de.omegazirkel.risingworld.tools.ExternalDataConsent;
import de.omegazirkel.risingworld.tools.ExternalDataConsent.Purpose;
import de.omegazirkel.risingworld.tools.ExternalDataConsent.Status;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.bridge.AdvancedChatBridge;
import de.omegazirkel.risingworld.tools.privacy.PlayerErasureService;
import net.risingworld.api.Server;
import net.risingworld.api.database.WorldDatabase;
import net.risingworld.api.events.player.PlayerChatEvent;
import net.risingworld.api.objects.Player;

public final class AdvancedChatService {
    private static final String FEATURE = "advancedChat";
    private final OZAdvancedChat plugin;
    private final PluginSettings settings;
    private final I18n i18n;
    private final InGameChat display;
    private final ChatChannels channels;
    private final ChatChannelBar bar;
    private final Map<Integer, Long> nextWebSend = new java.util.HashMap<>();
    private final Map<Integer, ChatIdentity> onlineIdentities = new java.util.HashMap<>();
    private AutoCloseable feature;
    private AutoCloseable consent;
    private AutoCloseable chatDecision;
    private AutoCloseable managerDecision;
    private AutoCloseable erasure;
    private boolean running;
    private boolean conflict;
    private int tickNumber;
    private String previousStatus;

    public AdvancedChatService(OZAdvancedChat plugin, PluginSettings settings, I18n i18n) {
        this.plugin = plugin;
        this.settings = settings;
        this.i18n = i18n;
        display = new InGameChat(settings);
        channels = new ChatChannels(plugin, settings, i18n, display);
        bar = new ChatChannelBar(plugin, settings, channels, i18n, this::operational);
    }

    public void enable() {
        running = true;
        configureRouting();
        consent = ExternalDataConsent.registerPurpose(Purpose.ADVANCED_CHAT, this::operational, false);
        chatDecision = ExternalDataConsent.registerDecisionListener(Purpose.ADVANCED_CHAT, this::decisionChanged);
        managerDecision = ExternalDataConsent.registerDecisionListener(Purpose.MANAGER, this::decisionChanged);
        erasure = PlayerErasureService.register("advanced-chat", request -> {
            invalidate(request.playerDbId());
            return true;
        });
        for (Player player : Server.getAllPlayers()) {
            if (player.isSpawned()) bar.restore(player);
        }
        tick();
    }

    public void setLegendVisible(Player player, boolean visible) {
        if (running) bar.setVisible(player, visible);
    }

    public void channelsCommand(Player player, String command) {
        bar.command(player, command);
    }

    public void disable() {
        running = false;
        bar.clear();
        channels.clearPending();
        AdvancedChatBridge.uninstall(plugin);
        close(feature);
        feature = null;
        close(consent);
        close(chatDecision);
        close(managerDecision);
        close(erasure);
        nextWebSend.clear();
        onlineIdentities.clear();
    }

    private static void close(AutoCloseable registration) {
        if (registration == null) return;
        try { registration.close(); }
        catch (Exception ex) { OZAdvancedChat.logger().warn("Advanced Chat registration cleanup failed"); }
    }

    private void tick() {
        if (!running) return;
        reconcile();
        bar.refresh();
        String status = status();
        if (!status.equals(previousStatus)) {
            OZAdvancedChat.logger().info("Advanced Chat state: " + status);
            previousStatus = status;
        }
        if ("ready".equals(status)) {
            for (Player player : Server.getAllPlayers()) {
                onOnlinePlayer(player);
            }
            if (++tickNumber % 15 == 0) {
                onlineIdentities.keySet().removeIf(id -> Server.getPlayerByDbID(id) == null);
                long now = System.nanoTime();
                nextWebSend.values().removeIf(deadline -> now >= deadline);
            }
        }
        plugin.executeDelayed(1, this::tick);
    }

    public void configureRouting() {
        if (!running) return;
        if (!AdvancedChatBridge.install(plugin, settings.chatPriority, settings.chatPrefixes(),
                Map.of("discord", settings.discordOriginIndicator, "gi", settings.intercomOriginIndicator,
                        "gi-select", settings.intercomOriginIndicator), display::render,
                event -> running && channels.select(event.getPlayer(), event.getChatMessage()) != null)) {
            OZAdvancedChat.logger().warn("Advanced Chat bridge already has a renderer");
        }
    }

    private boolean managerConflict() {
        return !settings.chatPriority
                && PublicChatRouting.discordOwnership(plugin) == PublicChatRouting.DiscordOwnership.CONFLICT;
    }

    public void reconcile() {
        conflict = settings.enabled && managerConflict();
        boolean offer = running && settings.enabled && !conflict && PublicChatRouting.serverChatEnabled();
        if (offer && feature == null) feature = OZTools.registerGameConnectorRequest(FEATURE, this::request);
        if (!offer && feature != null) {
            close(feature);
            feature = null;
        }
    }

    public boolean operational() {
        return running && settings.enabled && feature != null && PublicChatRouting.serverChatEnabled()
                && !managerConflict()
                && OZTools.isGameConnectorFeatureReady(FEATURE);
    }

    public String status() {
        if (conflict) return "conflict";
        if (operational()) return "ready";
        return settings.enabled ? "waiting" : "disabled";
    }

    public void onSpawn(Player player) {
        bar.restore(player);
        reconcile();
        if (conflict && player.isAdmin() && !player.hasAttribute("ozadvancedchat.conflictNotice")) {
            player.setAttribute("ozadvancedchat.conflictNotice", true);
            player.sendTextMessage(i18n.get("tc.chat.conflict", player));
        }
        if (operational()) onOnlinePlayer(player);
    }

    public void onDisconnect(Player player) {
        bar.hide(player);
        channels.clearPending(player);
        onlineIdentities.remove(player.getDbID());
    }

    private void onOnlinePlayer(Player player) {
        if (!player.isConnected()) return;
        ExternalDataConsent.notifyPending(player, Purpose.ADVANCED_CHAT, plugin.getDescription("name"),
                i18n.get("tc.chat.consent", player));
        if (!ExternalDataConsent.isGranted(player, Purpose.ADVANCED_CHAT)) return;
        ChatIdentity identity = ChatIdentity.of(player);
        ChatIdentity previous = onlineIdentities.put(identity.playerId(), identity);
        if (previous != null && !previous.characterName().equals(identity.characterName())) {
            invalidate(identity.playerId());
        }
    }

    private void decisionChanged(int playerId, Status decision) {
        if (decision != Status.ACCEPTED) invalidate(playerId);
    }

    private void invalidate(int playerId) {
        onlineIdentities.remove(playerId);
        JsonObject event = new JsonObject();
        event.addProperty("kind", "invalidate");
        event.addProperty("playerId", playerId);
        if (operational() && !OZTools.publishGameConnectorEvent(FEATURE, event)) {
            // A feature withdrawal invalidates backend data when a revocation cannot be delivered.
            close(feature);
            feature = null;
        }
    }

    public void onChat(PlayerChatEvent event) {
        if (event.isCancelled() || !running) return;
        Player player = event.getPlayer();
        String raw = event.getChatMessage();
        ChatChannels.Selection selection;
        try {
            selection = channels.select(player, raw);
        } catch (RuntimeException failure) {
            event.setCancelled(true);
            player.sendTextMessage(i18n.get("tc.channel.settings_unavailable", player));
            OZAdvancedChat.logger().warn("Could not read Advanced Chat channel selection");
            return;
        }
        if (selection == null && (usesStandaloneRouting(player, raw)
                || (!settings.formatChat && settings.gameChatColor.isEmpty() && !operational()))) {
            return;
        }
        event.setCancelled(true);
        if (!PublicChatRouting.canSend(player)) return;
        channels.clearPending(player);
        try {
            deliverSelected(player, raw, selection);
        } finally {
            bar.refresh(player);
        }
    }

    private void deliverSelected(Player player, String raw, ChatChannels.Selection selection) {
        if (selection != null && !selection.key().equals(ChatChannels.LOCAL)) {
            channels.deliver(player, selection);
            return;
        }
        if (selection != null) {
            player.deleteAttribute("gilastch");
            channels.remember(player, ChatChannels.LOCAL);
        }
        sendLocal(player, selection == null ? raw : selection.text());
    }

    private boolean usesStandaloneRouting(Player player, String raw) {
        return PublicChatRouting.intercomRoutesNative(plugin, player, raw)
                || (!AdvancedChatBridge.active("discord") && PublicChatRouting.discordRoutesNative(plugin));
    }

    private void sendLocal(Player player, String raw) {
        if (raw.isBlank()) return;
        String content = ChatText.content(raw, PublicChatRouting.canUseRichText(player));
        if (content == null) {
            player.sendTextMessage(i18n.get("tc.chat.invalid", player));
            return;
        }
        boolean manager = operational();
        if (manager && !ExternalDataConsent.isGranted(player, Purpose.ADVANCED_CHAT)) {
            player.sendTextMessage(i18n.get("tc.chat.consent", player));
            return;
        }
        ChatIdentity identity = ChatIdentity.of(player);
        display.deliver(identity, content, settings.gameChatColor, null,
                recipient -> !manager || ExternalDataConsent.isGranted(recipient, Purpose.ADVANCED_CHAT));
        if (!manager) return;

        JsonObject message = message(identity, UUID.randomUUID().toString(), content, "game");
        JsonObject eventData = new JsonObject();
        eventData.addProperty("kind", "message");
        eventData.add("message", message);
        if (!OZTools.publishGameConnectorEvent(FEATURE, eventData)) {
            player.sendTextMessage(i18n.get("tc.chat.unconfirmed", player));
        }
    }

    private JsonObject request(JsonObject input) {
        if (!operational()) return status("unavailable");
        String action = string(input, "action");
        if ("presence".equals(action)) return presence();
        if (!"access".equals(action) && !"send".equals(action)) return status("invalid");
        String steamId = string(input, "steamId");
        if (!steamId.matches("[0-9]{17}") || Server.isPlayerBanned(steamId)) return status("membership");

        Player player = Server.getPlayerByUID(steamId);
        boolean online = player != null && player.isConnected();
        ChatIdentity identity;
        try {
            identity = online ? ChatIdentity.of(player)
                    : ChatIdentity.lookup(plugin.getWorldDatabase(WorldDatabase.Target.Players), steamId);
        } catch (SQLException ex) {
            return status("unavailable");
        }
        // Manager authenticates the Steam account. Resolve its membership and
        // current world-specific consent on both access and every send.
        WebAccess access = webAccess(identity, id -> ExternalDataConsent.isGranted(id, Purpose.MANAGER),
                online, online && PublicChatRouting.canSend(player));
        if (access.denial() != null) return status(access.denial());
        identity = identity.forManager(ExternalDataConsent.isGranted(identity.playerId(), Purpose.ADVANCED_CHAT));
        if ("access".equals(action)) {
            JsonObject response = status("authorized");
            response.add("player", identity.json());
            response.addProperty("canSend", access.canSend());
            return response;
        }
        if (!access.canSend()) return status("restricted");
        return send(input, identity, online && PublicChatRouting.canUseRichText(player));
    }

    record WebAccess(String denial, boolean canSend) {}

    static WebAccess webAccess(ChatIdentity identity, java.util.function.IntPredicate managerConsent,
            boolean online, boolean livePermission) {
        if (identity == null || identity.playerId() <= 0 || identity.characterName().isBlank()) {
            return new WebAccess("membership", false);
        }
        if (!managerConsent.test(identity.playerId())) return new WebAccess("manager_consent", false);
        return new WebAccess(null, !online || livePermission);
    }

    private JsonObject send(JsonObject input, ChatIdentity identity, boolean richText) {
        String id = string(input, "id");
        String content = ChatText.content(string(input, "content"), richText);
        if (!id.matches("[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}") || content == null) return status("invalid");
        long now = System.nanoTime();
        Long deadline = nextWebSend.get(identity.playerId());
        if (deadline != null && now < deadline) return status("rate_limited");
        nextWebSend.put(identity.playerId(), now + 1_000_000_000L);
        if (!operational()) return status("unavailable");
        display.deliver(identity, content, settings.webChatColor, settings.webOriginIndicator,
                recipient -> ExternalDataConsent.isGranted(recipient, Purpose.ADVANCED_CHAT));
        JsonObject response = status("delivered");
        response.add("message", message(identity, id, content, "web"));
        return response;
    }

    private JsonObject presence() {
        JsonArray players = new JsonArray();
        for (Player player : Server.getAllPlayers()) {
            if (player.isConnected() && ExternalDataConsent.isGranted(player, Purpose.ADVANCED_CHAT)) {
                players.add(ChatIdentity.of(player).json());
            }
        }
        JsonObject response = new JsonObject();
        response.add("players", players);
        return response;
    }

    private JsonObject message(ChatIdentity player, String id, String content, String origin) {
        JsonObject message = player.json();
        message.addProperty("id", id);
        message.addProperty("timestamp", Instant.now().toString());
        message.addProperty("content", content);
        message.addProperty("origin", origin);
        message.addProperty("originIndicator", display.indicator(
                "game".equals(origin) ? settings.gameOriginIndicator : settings.webOriginIndicator));
        return message;
    }

    private static JsonObject status(String status) {
        JsonObject response = new JsonObject();
        response.addProperty("status", status);
        return response;
    }

    private static String string(JsonObject input, String key) {
        JsonElement element = input.get(key);
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()
                ? element.getAsString() : "";
    }
}
