# OZ Advanced Chat

OZ Advanced Chat formats native chat and optionally connects the public
server channel to Rising World Manager through the OZ Tools GameConnector.
Discord Connect, Global Intercom and Player Factions are optional.

## Setup

- Build with Java 25, Maven and the bundled Rising World PluginAPI 0.9.4.
- Install OZ Tools 0.36.0 or later.
- To connect Manager Chat, enable GameConnector in OZ Tools and set `enabled`
  in the current world's Advanced Chat settings. The connection defaults to
  disabled. Local formatting works independently of the connection.
- Use `/ac open` for the radial menu, `/ac status` for Manager Chat status,
  and `/ozt privacy` to manage consent.

## Channels

| Prefix | Destination |
| --- | --- |
| `!` | The server's public channel |
| `$` | Members of the sender's current faction |
| `§` | Discord with Advanced Chat priority and an available Discord route |
| `#` | The player's Intercom default with Advanced Chat priority and an available Intercom route |
| `##id` | Select that Intercom default, with optional text |

`chatPriority` defaults to off. Switch it on to send and display registered
Discord and Intercom messages through Advanced Chat. Both integrations keep
their existing native behavior with priority off. A live standalone Discord
route still receives its native inputs when its bridge registration is
unavailable. The local, faction and integration prefixes are configurable.
Prefixes must be unique and the longest matching prefix wins. Invalid or
duplicate settings in the world file restore the default prefix set.

Under Advanced Chat player settings, **Remember my last chat channel** is
off by default. When on, an explicit successful selection becomes the
destination of the next unprefixed message. Enter `!` with optional text
to select the public channel. A remembered channel that becomes unavailable
or denies access consumes the pending message and switches the player back
to local chat. Faction chat requires current membership and is visible only
to connected members of that same faction.

## Formatting and consent

Use native color pickers with previews for game, web and faction chat.
In game, the selected color ends at the colon after the sender. The message body stays white, including when the sender uses inline color tags.
Configure optional language and group prefixes. Origin indicators default to
🌍 for web messages in the game, 🕹️ for game messages in Manager, 📢 for
Discord, 📡 with the Intercom channel, and 🛜 for faction chat. Disable
`originIndicators` to hide the indicators for Advanced Chat delivery.

When Manager Chat is connected, public chat sending and receiving require
Advanced Chat consent. Web access additionally requires verified Steam
authentication, membership on the selected server and Manager consent.
Discord and Intercom continue to enforce their own consent and access rules.
Faction messages stay in the game.

## Native UI and moderation

The bundled 0.9.4 API and the public documentation expose methods to show,
focus, prefill or hide native chat and an event for submitted messages. A
native chat-open event, input bounds and a way to attach controls beside the
input are unavailable. Use `/ac channels` to toggle a vertical HUD below chat on the left or
`/ac channels on` and `/ac channels off` to set its visibility. The **Show chat legend** switch
in Advanced Chat player settings controls the same per-world preference.
The GI hints show how to send (`#text`) and change the default (`##channel`).
The GI button selects the route even when the personal channel name is unavailable.
GI checks consent, connection and membership when sending.
Each row shows the channel icon and configured prefix followed by `text`. Gold marks the active destination.
It starts hidden and leaves cursor control to the game. With a visible cursor,
click a destination to select it for the next message. With channel memory
enabled, the choice persists. An explicit prefix takes precedence. Hiding
the bar leaves the choice intact. The GI tooltip includes the personal channel name when available. See the [Player API](https://javadoc.rising-world.net/latest/net/risingworld/api/objects/Player.html)
and the [chat event API](https://javadoc.rising-world.net/latest/net/risingworld/api/events/player/PlayerChatEvent.html).

The plugin enforces the resolved native and area chat permissions.
Sending from Manager requires a connected character with a current chat
permission. Offline membership and character names are verified through the
player database. An offline character's automatic language can be unknown.
Private messages and commands use separate game events. Third-party plugins
adding channels or moderation require compatible event handling. Keep
optional OZ Events chat journaling disabled where Advanced Chat operates.
Native game logging follows the game server settings.
