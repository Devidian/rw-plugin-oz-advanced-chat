# History

## Unreleased

## [0.4.2] - 2026-12-20

- The chat legend now appears by default while you type. If you already turned it off, it stays off. Toggle it in player settings or with /ac channels.

## [0.4.1] - 2026-12-18

- Verified server members with Manager consent can send plain text from the web while their character is offline and the server is connected.
- Advanced Chat consent controls in-game participation and sharing your group and language. Connected players still need chat permission.
- Requires Rising World 0.9.4.5 and OZ Tools 0.38.1.

## [0.4.0] - 2026-12-18

- The legend appears below the left edge of the chat input while typing and closes with it. You can enable the optional shortcut in player settings.
- Requires Rising World 0.9.4.5 and OZ Tools 0.37.0.

## [0.3.0] - 2026-12-14

- Show a personal chat legend below the chat input from player settings or with `/ac channels`. Visibility is saved per world and starts off.
- Click a channel with the cursor available or use the displayed prefixes. Gold marks the active destination. With channel memory off, a click selects the next message only.
- Global Intercom shows separate shortcuts for sending and choosing a channel. It checks access before sending.
- Updated the Advanced Chat icon. Requires OZ Tools 0.36.0 or later.

## [0.2.0] - 2026-12-13

- Format local chat even without Manager. Configure origin indicators, colors and channel prefixes.
- Optionally route Discord and Global Intercom through Advanced Chat. Remember the last channel per player and use ! for local chat.
- Use $ for private faction chat. Lost access blocks the pending message and resets the selection.
- Requires OZ Tools 0.36.0. Install Tools first. Chat colors apply through the colon and message text stays white.

## [0.1.0] - 2026-12-10 | Rising World 0.9.4

- Add consent-gated public server chat with Rising World Manager.
- Preserve native chat during external outages and respect DiscordConnect ownership.
- Resolve sender identity and effective permissions on the game server.
