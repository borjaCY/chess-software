# chess-software

Online chess for two players: a Javalin server keeps the rooms and the games, and a Swing client lets each player join a room and play in real time. Both sides follow a hexagonal architecture and share the same chess core.

Software Engineering II project, ULPGC.

<p>
  <img src="docs/images/game.png" alt="A game seen by the black player" width="400">
  <img src="docs/images/replay.png" alt="Replay of a finished game" width="330">
</p>

## Features

- Create a room or join one with its code; the creator plays white.
- Moves are validated by the server: turn, piece movement, castling, check, checkmate and stalemate.
- The opponent's moves appear instantly through a WebSocket.
- Captured pieces are shown above and below the board.

  <img src="docs/images/captured.png" alt="Captured pieces above and below the board" width="300">

- When a game ends, each player can play again, watch the replay or exit.
- **Replay** (own idea): any finished game can be watched move by move with `|<`, `<`, `>` and `>|`.
- Rooms and games are stored in SQLite, so they survive a server restart.

## Modules

| Module | Contents | Depends on |
| --- | --- | --- |
| `chess-core` | Chess model (`Game`, `Position`, `Board`, `Piece`, `Move`) and rules (`MoveValidator`, `Attacks`, `Referee`) | nothing |
| `game-service` | Server: rooms, use cases, ports and adapters (HTTP, WebSocket, SQLite) | `chess-core` |
| `chess-client` | Swing client: presenters, ports and adapters (HTTP client, WebSocket, Swing) | `chess-core` |

The core has no dependencies, so the server and the client share exactly the same rules without depending on each other.

## Architecture

Each application is split into `architecture` (what it does) and `infrastructure` (how it does it). Dependencies always point inwards: the use cases and presenters only know interfaces (ports), and `Main` chooses the real implementations (composition root).

```
game-service                                   chess-client
├── architecture                               ├── architecture
│   ├── model      Player, Room, RoomStatus    │   ├── model       Session, WaitingRoom
│   ├── operations CreateRoom, JoinRoom,       │   ├── ports       ChessService, BoardDisplay,
│   │              ListRooms, AddMove, ...     │   │               ReplayDisplay
│   └── ports      GameStore, RoomStore,       │   └── presenters  GamePresenter, ReplayPresenter
│                  RoomNotifier, serializers   └── infrastructure
└── infrastructure                                 ├── adapters    HttpChessService
    ├── Main       routes and wiring               └── swing       SwingBoardDisplay,
    └── adapters   SqliteGameStore,                                SwingReplayDisplay
                   SqliteRoomStore,
                   WebSocketRoomNotifier,
                   MoveListGameSerializer
```

Changing a technology means writing another adapter and changing one line in `Main`: the game store went from files to SQLite, and the notifier from a no-op lambda to WebSockets, without touching any use case.

## Design patterns

| Pattern | Where |
| --- | --- |
| Command | `Operation`: every use case is an object with `execute(Input)` |
| Factory Method | `Operation.Output.of(...)` and `Output.error(...)` |
| Adapter | `SqliteGameStore`, `SqliteRoomStore`, `WebSocketRoomNotifier`, `MoveListGameSerializer`, `HttpChessService`, `SwingBoardDisplay` |
| Observer | `Observer`/`MoveValidator` on `Game`; `RoomNotifier` and the WebSocket subscriptions; `ChessService.Listener`; `BoardDisplay.MoveListener` |
| Iterator | `Game implements Iterable<Position>`, used by the replay |
| Composite | `PieceMovementRule` combines one rule per piece |
| Model-View-Presenter | `GamePresenter` and `ReplayPresenter` with their display ports |

## Server API

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/rooms` | Rooms waiting for an opponent |
| `POST` | `/rooms?playerName=` | Create a room (and its game); the creator plays white |
| `POST` | `/rooms/{roomCode}/join?playerName=` | Join a room as black |
| `POST` | `/rooms/{roomCode}/moves?playerId=&from=&to=` | Make a move |
| `GET` | `/?id=` | Moves of a game, for example `e2e4 e7e5` |
| `WS` | `/rooms/{roomCode}/events` | Events: `PLAYER_JOINED`, `MOVE_MADE`, `GAME_OVER` |

Every response is JSON. Errors share the same shape:

```json
{"error":"NOT_YOUR_TURN","message":"It is not your turn"}
```

| Status | When |
| --- | --- |
| 400 | Missing data, invalid square or illegal move |
| 403 | Not your turn, or you are not in the room |
| 404 | The room does not exist |
| 409 | The room is full, the game has not started or the game is over |
| 500 | Unexpected server error |

## Running

Requirements: JDK 26 and Maven 3.9 or later.

1. Start the server: run `software.ulpgc.chess.infrastructure.Main` in `game-service`. It listens on `http://localhost:8080` and creates `chess.db`.
2. Start a client: run `software.ulpgc.chess.client.Main` in `chess-client`, type a name and leave the room code empty to create a room. The room code is shown in the window title.
3. Start a second client, type another name and the room code to join.

To run two clients from IntelliJ, enable **Allow multiple instances** in the run configuration.

## Tests

```bash
mvn test
```

78 tests: 50 in `chess-core` (piece movement, positions, games, validation, checkmate and stalemate, captured pieces, notation), 18 in `game-service` (use cases with test doubles) and 10 in `chess-client` (presenters with fake service and fake display, no server or window needed).
