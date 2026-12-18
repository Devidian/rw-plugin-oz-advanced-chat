# Advanced Chat runtime checks

Use Development with two connected players, the matching Tools candidate and
the isolated Manager. Give the messages distinct text so duplicate delivery
can be counted. For faction tests, switch the second player's membership or
use a third connected player as a non-member observer.

1. With Manager disabled, send local chat in both directions. Each client
   sees exactly one formatted line. Verify the default settings leave
   remembering and priority disabled. With priority off, installed Discord
   Connect and Intercom process their standalone input as before.
2. Enable Manager Chat with Discord's native route disabled or Advanced Chat
   priority enabled. With one player accepting and one declining Advanced
   Chat consent, verify only the accepting player can send and receive
   public chat in game. Private messages still work. Grant Manager consent
   and sign in with Steam. Verify exactly one delivery in both directions
   and one merged presence entry across browser tabs.
3. Revoke Advanced Chat consent. Confirm group and language are hidden and
   web chat remains available. Leave the game and send plain text from the
   web. Rejoin, revoke Manager consent and verify web access is denied. Interrupt the
   connector and verify local formatting continues without publishing those
   messages on reconnect.
4. With priority on and both integrations ready, send normal local chat,
   `§Discord sample`, `##channel`, `#Intercom sample` and `!Local sample`.
   Confirm all messages reach only their selected route once. After a reload
   with custom Discord and Intercom prefixes, test actual longest matches
   and check that an unavailable integration prefix produces a notice and
   no public message.
5. Turn remembering on, send to a channel, reconnect, and send unprefixed
   text. Verify the same destination after restart. Remove that provider or
   revoke its access, then send another unprefixed message. Verify a notice,
   a reset, and no copy of that message anywhere. A new message then uses
   local chat. Repeat with remembering off, including `!` stripping the
   prefix for that message.
6. Send `$Faction sample` as a member. Verify one line for eligible faction
   members only, without any output in Manager, Intercom or Discord. Lose
   membership while faction chat is remembered and confirm the attempted
   message is withheld and local chat is selected for subsequent messages.
7. Test a sender with `info_chat=false`, and repeat with rich text, emojis,
   language and group formatting switches. Open each native color picker,
   preview and save a color, reload, and confirm the intended directions
   change. Disable origin indicators and repeat local, web, faction, Discord
   and Intercom delivery. Verify indicators disappear and routing is unchanged.

Native chat input controls are unavailable in the documented PluginAPI.
Prefix tests exercise channel selection without changing chat focus or
visibility.

## Manual channel HUD

- Verify vertical icon buttons below chat, gold active row and keyboard hints after changing server prefixes.

- Start hidden. Toggle with `/ac channels`, repeat `on` and `off` without duplicates.
- Check cursor, focus and placement with native chat open and closed. Verify
  the HUD matches the player setting after reconnect and plugin reload.
- Toggle Show chat legend in player settings. Check the command and switch
  stay in sync and leave channel memory unchanged. Verify localized GI hints
  with and without access to the personal default. Verify the GI button
  selects GI in both cases and denied sends stay private. Check the single
  hints and the two-line GI block are vertically centered on their buttons.
- With memory off, click faction and send once. Check the next destination
  resets, and verify an explicit local prefix overrides the next selection.
- With memory on, select GI and change its default via `##channel`. Check
  the name and destination. Revoke access before sending and verify no
  public fallback. Verify Discord disappears when consent is revoked.
