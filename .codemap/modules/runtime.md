# Lifecycle, player events, configuration and UI examples
<!-- codemap-id: rw-plugin-oz-advanced-chat/runtime -->

## Responsibility

Lifecycle, player events, configuration and UI. Adapt the supplied classes and PluginSettings when creating a plugin. The descriptor entry class is the sole Rising World Listener and delegates to focused classes.

## Source and tests

- [`OZAdvancedChat`](../../src/de/omegazirkel/risingworld/OZAdvancedChat.java)
- [`AdvancedChatPluginRuntime`](../../src/de/omegazirkel/risingworld/advancedchat/runtime/AdvancedChatPluginRuntime.java)
- [`AdvancedChatPlayerEventHandler`](../../src/de/omegazirkel/risingworld/advancedchat/runtime/AdvancedChatPlayerEventHandler.java)
- [`PluginSettings`](../../src/de/omegazirkel/risingworld/advancedchat/PluginSettings.java)
- [`PluginGUI`](../../src/de/omegazirkel/risingworld/advancedchat/PluginGUI.java)

See the [repository index](../README.md) for lifecycle, build and cross-repository dependencies.

- [AdvancedChatService](../../src/de/omegazirkel/risingworld/advancedchat/chat/AdvancedChatService.java) gates public chat, evaluates consent and handles connector requests.
