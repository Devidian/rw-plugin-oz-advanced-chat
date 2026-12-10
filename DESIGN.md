# Advanced Chat design

The descriptor entry delegates to the template-derived runtime and
`AdvancedChatService`. The latter owns the game-side chat state and connector
request handlers. `PublicChatRouting` evaluates Discord ownership, native
permissions and Global Intercom selection. `ChatIdentity` projects only
server-scoped data and `ChatText` translates the supported rich-text subset.

OZ Tools owns consent storage and GameConnector authentication. Manager
Backend owns browser access and the volatile message history. Manager
Frontend consumes the same contract in all three chat views.

The template's sensitive example setting was removed because the
GameConnector manages credentials. Its settings, UI, data, optional
integration adapters and lifecycle responsibilities remain in their original
components.
