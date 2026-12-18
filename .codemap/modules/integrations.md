# Optional chat integrations
<!-- codemap-id: rw-plugin-oz-advanced-chat/integrations -->

## Responsibility

Advanced Chat installs the optional chat renderer and routing configuration in
OZ Tools. Discord and Global Intercom still own access and transport. Factions
answers live membership queries for private chat. The Manager connector keeps
its established origin values and supports optional indicator metadata.

Verified offline members with Manager consent can send plain text. Advanced Chat consent controls in-game participation and profile details.

## Dependencies

- `rw-plugin-oz-tools/shared-api` — shared chat bridge, faction lookup, consent and GameConnector. [Service](../../src/de/omegazirkel/risingworld/advancedchat/chat/AdvancedChatService.java)

## Source and tests

- [ManagerChatAccessTest](../../src-test/de/omegazirkel/risingworld/advancedchat/chat/ManagerChatAccessTest.java)

- [AdvancedChatService](../../src/de/omegazirkel/risingworld/advancedchat/chat/AdvancedChatService.java)
- [ChatChannels](../../src/de/omegazirkel/risingworld/advancedchat/chat/ChatChannels.java)

The template retains these examples.

- [`MailBridge`](../../src/de/omegazirkel/risingworld/advancedchat/MailBridge.java)
- [`WalletBridge`](../../src/de/omegazirkel/risingworld/advancedchat/WalletBridge.java)
- [`DiscordBridge`](../../src/de/omegazirkel/risingworld/advancedchat/DiscordBridge.java)

See the [repository index](../README.md) for lifecycle, build and cross-repository dependencies.
