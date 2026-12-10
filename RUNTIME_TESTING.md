# Runtime checks

Use a Development game server with two connected players and the matching
isolated Manager backend and frontend.

1. With Advanced Chat disabled or the GameConnector unavailable, verify that
   both players can exchange native public chat. Verify that pending
   Advanced Chat consent does not prompt in this state.
2. With the bot explicitly inactive and the connector authenticated, enable
   Advanced Chat. A pending player should see one prompt. Have one player
   accept and the other decline. Only the accepting player can use the
   integrated public chat. Private messages and Intercom channels still work.
3. Enable Manager consent for the accepting player. Sign in with that
   player's Steam account, compare the selected character in Server Chat,
   send one web message and one game message, and verify one delivery each.
   Open a second browser tab and check for one merged presence entry.
4. Revoke Advanced Chat, then verify web history, presence and sending are
   removed for the affected player. Check an existing subscriber for removal
   of that character's cached messages. Repeat with Manager consent and
   verify that independent in-game Advanced Chat access still works.
5. Interrupt the GameConnector, check native fallback, exchange one native
   message and confirm that it is absent from Manager after reconnection.
   Reactivate DiscordConnect and check that administrators receive the
   conflict message and Advanced Chat is unavailable.
6. Set `info_chat=false` for the sending character. Check that the game and
   web paths both honor the permission. Repeat with markup, emojis and the
   language and group formatting switches.
