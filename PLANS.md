# OZ Advanced Chat plan

- [x] Check offline Manager access and separate in-game chat consent from web access.
- [x] Adapt the Java 25 Maven template, radial menu and world settings.
- [x] Register public chat, the dedicated consent purpose and versioned Manager transport.
- [x] Keep native fallback while Manager transport is unavailable.
- [x] Add a personal chat legend with persistent visibility and configurable prefix hints.
- [ ] Verify runtime permissions, Unicode, consent and Global Intercom with two connected players.

The protocol uses OZ Tools and Manager. Disabling the feature removes its
connector registration and restores native chat. See [runtime checks](RUNTIME_TESTING.md).
