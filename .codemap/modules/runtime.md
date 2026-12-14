# Lifecycle, player events, configuration and UI
<!-- codemap-id: rw-plugin-oz-advanced-chat/runtime -->

## Responsibility

The descriptor entry class is the sole Rising World Listener and delegates to
focused classes. `ChatChannels` separates channel selection from delivery.
Tools player settings store channel preferences. `InGameChat` renders to the
destination's audience after the destination has been resolved.

## Source and tests

- [`OZAdvancedChat`](../../src/de/omegazirkel/risingworld/OZAdvancedChat.java)
- [`AdvancedChatPluginRuntime`](../../src/de/omegazirkel/risingworld/advancedchat/runtime/AdvancedChatPluginRuntime.java)
- [`AdvancedChatPlayerEventHandler`](../../src/de/omegazirkel/risingworld/advancedchat/runtime/AdvancedChatPlayerEventHandler.java)
- [`PluginSettings`](../../src/de/omegazirkel/risingworld/advancedchat/PluginSettings.java)
- [`PluginGUI`](../../src/de/omegazirkel/risingworld/advancedchat/PluginGUI.java)

See the [repository index](../README.md) for lifecycle, build and cross-repository dependencies.

- [AdvancedChatService](../../src/de/omegazirkel/risingworld/advancedchat/chat/AdvancedChatService.java) gates public chat, evaluates consent and handles connector requests.

- [ChatChannelBar](../../src/de/omegazirkel/risingworld/advancedchat/chat/ChatChannelBar.java) restores per-world legend visibility on spawn and reload and validates clicks.
- [ChatChannelPreferences](../../src/de/omegazirkel/risingworld/advancedchat/chat/ChatChannelPreferences.java)
- [InGameChat](../../src/de/omegazirkel/risingworld/advancedchat/chat/InGameChat.java)
- [ChatChannelsTest](../../src-test/de/omegazirkel/risingworld/advancedchat/chat/ChatChannelsTest.java)
