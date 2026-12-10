# OZ Advanced Chat

OZ Advanced Chat connects the public Rising World server chat to the Rising
World Manager. It uses the authenticated OZ Tools GameConnector and the
Manager's browser WebSocket endpoint.

## Setup

- Build with Java 25, Maven and the bundled Rising World PluginAPI 0.9.4.
- Install OZ Tools 0.33.0 or later and use a Manager backend and frontend with Advanced Chat support.
- Enable the GameConnector in OZ Tools and set `enabled` in the current
  world’s Advanced Chat settings. The default is disabled.
- DiscordConnect can remain installed with its bot explicitly disabled. An
  active or indeterminate bot configuration takes precedence during outages
  and reconnects. Upgrade DiscordConnect to a build exposing its ownership
  state when both plugins are installed.
- Use `/ac open` for the radial menu, `/ac status` for status and
  `/ozt privacy` to manage consent.

The admin settings control optional chat formatting, language and group
prefixes. The group prefix defaults to off. Set `gameChatColor` and
`webChatColor` to an optional hex color such as `#34ABEF` or `#0AF` for
game-origin and web-origin messages in the game. Existing world settings
take precedence over the defaults. Web messages always carry a localized
web origin label in the game. Game chat needs Advanced Chat consent. Web
access additionally requires verified Steam authentication, membership
on the selected server and Manager consent.

## Compatibility

The plugin API exposes resolved native and area permissions for connected
players. Sending from the web requires a connected character with a current
chat permission. The server verifies offline membership and character names
against its player database. An offline character’s automatic language can
be unknown. Private messages and commands use separate game events. Public
chat is distinguished from Global Intercom using its routing predicate.
Other plugins adding channels or implementing moderation after this listener
need a compatible routing or moderation interface. Keep optional OZ Events
chat journaling disabled where Advanced Chat operates. Native game logging
follows the game server settings.

The installed world, consent settings and roles stay authoritative through
reloads. Disable Advanced Chat, remove the Manager capability or interrupt the
connector to return to native chat.
