# EdgeScape

A PKing-focused RuneScape Private Server built on the 727 client (pre-EOC 2012) using the [Darkan](https://github.com/JesseGuerrero/rsps-community) server fork.

## Requirements

- Docker (for MongoDB)
- JDK 19 — place in `.jdk/jdk-19.0.2+7/` (server)
- JDK 21 via Homebrew (client)
- Game cache — download and place in `cache/`

## Running

```bash
make server   # starts MongoDB + builds & runs server on :43595
make client   # builds & runs client connecting to 127.0.0.1
make clean    # stops MongoDB, cleans builds
```

## Modifications from Darkan

### Lobby Bypass
The original Darkan architecture uses a separate lobby server for authentication. EdgeScape bypasses it entirely — the client connects directly to the world server.

- **Client**: `MaterialProp35.lobbyLogin()` calls `worldLogin()` directly instead of lobby auth
- **Client**: `QuickChatMessage` and `Class279` reconnection paths use `GAME_CONNECTION_CONTEXT` with `lobbyStage=273`
- **Client**: `Static.LOBBY_AUTH_TOKEN` initialized to `""` to prevent NPE (normally set during lobby auth)
- **Server**: `WorldLoginDecoder` creates accounts directly with `Rights.OWNER` instead of calling `LobbyCommunicator.authWorldLogin()`
- **Server**: `Player.run()` skips `LobbyCommunicator.addWorldPlayer()` which would force-logout when the lobby is unreachable

### JS5 Cache Handshake Fix
The JS5 handler in `BaseWorldDecoder.decodeJS5()` was rewritten to properly read the client's handshake format: `byte(length) + int(CLIENT_VERSION) + int(CLIENT_BUILD) + int(CUSTOM_BUILD) + string(token)`. Uses `GrabEncoder` and `session.sendGrabStartup()` to respond with the 27 grab server keys.

### PK Shops
Two Edgeville PK shops added via the plugin system:

- **Melee/Range Shop** (NPC 3223) — weapons, armor, ammunition
- **Magic/Supplies Shop** (NPC 3225) — runes, food, potions, teleports

Defined in `EdgePKShops.java` with JSON configs in `data/items/shops/`.

### Build Commands
Quick gear setup commands: `::pure`, `::zerker`, `::main`, `::hybrid`, `::reset` — sets combat stats and loads appropriate equipment.

### NPC Spawns
Edgeville bank area NPC spawns configured in `data/npcs/spawns/edgepk.json`.

### Debug Logging
Login flow instrumented with `[SERVER LOGIN]` and `[LOGIN]` debug prints tracing every stage from JS5 handshake through world login to player initialization.

## Architecture

```
edgescape/
├── server/          # Darkan world server (JDK 19, Gradle, Netty, MongoDB)
├── client/          # Decompiled 727 client (JDK 21, Gradle)
├── cache/           # Game cache files (gitignored, ~1.6GB)
├── .jdk/            # Local JDK 19 install (gitignored)
├── docker-compose.yml
└── Makefile
```

## Protocol Reference

| Stage | Client Sends | Server Responds |
|-------|-------------|-----------------|
| JS5 Connect | `byte(15) + byte(len) + int(6) + int(727) + int(1) + string(token)` | `byte(0) + 27 grab keys (ints)` |
| Init Game | `byte(14)` | `byte(0)` |
| Game Login | `byte(16) + short(size) + int(727) + int(1) + RSA block + XTEA data + CRCs` | `byte(2) + byte(size) + login details` |

## Credits

- [Darkan / rsps-community](https://github.com/JesseGuerrero/rsps-community) — base server
- 727 client decompilation
