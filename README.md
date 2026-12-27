# chess-software

Chess project for Software Engineering II (ULPGC). Two players can play a game online: one creates a room, the other joins with the room code, and the moves show up on both screens. Finished games are saved and can be watched again.

The system has two applications: a server made with Javalin that keeps the rooms and the games, and a desktop client made with Swing.

<img src="docs/images/room.png" alt="Two clients playing in the same room" width="760">

*Two clients in room YS8RNY: Ana plays white (left) and Luis plays black (right).*

## Requirements and dependencies

- JDK 26
- Maven 3.9 or later

Libraries (Maven downloads them):

| Module | Library | Version |
| --- | --- | --- |
| game-service | Javalin (HTTP and WebSocket) | 7.2.4 |
| game-service | sqlite-jdbc | 3.54.1.0 |
| game-service | slf4j-simple (Javalin logs) | 2.0.20 |
| game-service, chess-client | Gson | 2.15.0 |
| all | JUnit Jupiter (tests) | 5.13.4 |

The client uses `java.net.http.HttpClient` and `java.net.http.WebSocket`, which come with the JDK.

## How to compile and run

```
mvn compile
```

1. **Server**: run `software.ulpgc.chess.infrastructure.Main` in `game-service`. It listens on port 8080 and creates the database file `chess.db` in the folder where it runs.
2. **Client**: run `software.ulpgc.chess.client.Main` in `chess-client`. Write your name and leave the room code empty to create a room. The room code appears in the window title.
3. **Second client**: run the client again, write another name and the room code.

In IntelliJ you have to tick "Allow multiple instances" in the run configuration to open two clients.

The defaults can be changed with environment variables:

| Variable | Used by | Default |
| --- | --- | --- |
| `CHESS_PORT` | server | `8080` |
| `CHESS_DB` | server | `chess.db` |
| `CHESS_SERVER` | client | `http://localhost:8080` |

The database is created automatically the first time (the tables are created with `CREATE TABLE IF NOT EXISTS`), so nothing has to be installed. `chess.db` is in the `.gitignore`.

## What it does

- Create a room and join it with its code. Whoever creates the room plays white.
- The server checks every move: whose turn it is, how each piece moves, castling, and that you don't leave your king in check.
- Checkmate and stalemate end the game.
- When the opponent moves, your board updates by itself (WebSocket).
- Captured pieces are shown above and below the board.
- After a game you can play again, watch the replay or exit.
- Rooms and games are saved in SQLite, so they are still there after restarting the server.

<img src="docs/images/gameover.png" alt="End of a game in both clients" width="760">

*Fool's mate in room JASGMR: both players get the result and can play again, watch the replay or exit.*

## Own idea: game replay

When a game ends, the "Watch replay" button opens the game from the beginning and you can go through it move by move with `|<`, `<`, `>` and `>|`.

<img src="docs/images/replay.png" alt="Replay of a finished game" width="480">

*Replay of the game above, at move 3 of 4.*

I chose this because the project already had to save the games to be able to check them later, and a replay is the most useful way to use that history from the client. It also fits the design: the server already stores the list of moves, and `Game` is `Iterable<Position>`, so it can give every position from the start without new server code.

## System architecture

```
 ┌──────────────┐   HTTP + JSON (rooms, moves)    ┌──────────────┐   JDBC   ┌──────────┐
 │ chess-client │ ──────────────────────────────▶ │ game-service │ ───────▶ │  SQLite  │
 │   (Swing)    │ ◀────────────────────────────── │  (Javalin)   │          │ chess.db │
 └──────────────┘   WebSocket (room events)       └──────────────┘          └──────────┘
```

The client never touches the database: it only talks to the server through the contract below.

The project has three Maven modules:

- `chess-core`: chess model and rules. It doesn't depend on anything.
- `game-service`: the server. Depends on `chess-core`.
- `chess-client`: the client. Depends on `chess-core`.

I moved the model and the rules to `chess-core` so the server and the client use the same code, and the client doesn't need the server as a dependency.

## Communication contract

HTTP routes (data goes in the path and in query parameters, answers are JSON):

| Method | Route | Answer |
| --- | --- | --- |
| `GET` | `/rooms` | `[{"roomCode":"K7QM2X","host":"Ana"}]` (rooms waiting for a player) |
| `POST` | `/rooms?playerName=Ana` | `201` `{"roomCode":"K7QM2X","gameId":"...","playerId":"...","color":"WHITE"}` |
| `POST` | `/rooms/{roomCode}/join?playerName=Luis` | `200` same fields with `"color":"BLACK"` |
| `POST` | `/rooms/{roomCode}/moves?playerId=...&from=e2&to=e4` | `200` `{"from":"e2","to":"e4"}` |
| `GET` | `/?id={gameId}` | moves of the game: `e2e4 e7e5` |

WebSocket `ws://localhost:8080/rooms/{roomCode}/events`. The server sends:

```
{"event":"PLAYER_JOINED","details":{"name":"Luis"}}
{"event":"MOVE_MADE","details":{"from":"e2","to":"e4"}}
{"event":"GAME_OVER","details":{"result":"BLACK_WINS"}}
```

The client sends a ping every 15 seconds so the server doesn't close the connection.

Errors always have the same shape, for example `403 {"error":"NOT_YOUR_TURN","message":"It is not your turn"}`:

| Status | Error | When |
| --- | --- | --- |
| 400 | `MISSING_DATA` | missing parameter or wrong square |
| 400 | `ILLEGAL_MOVE` | the move breaks the rules (the message says why) |
| 403 | `NOT_YOUR_TURN`, `NOT_IN_ROOM` | not your turn / you are not in that room |
| 404 | `ROOM_NOT_FOUND` | the room doesn't exist |
| 409 | `ROOM_FULL`, `GAME_NOT_STARTED`, `GAME_FINISHED` | room already has two players / no opponent yet / game over |
| 500 | `INTERNAL_ERROR` | unexpected error |

## Data model

| Concept | Class | Where |
| --- | --- | --- |
| User | `Player(id, name)` | `game-service` |
| Room | `Room(gameId, code, whitePlayer, blackPlayer, status)` | `game-service` |
| Room state | `RoomStatus`: `WAITING`, `PLAYING`, `FINISHED` | `game-service` |
| Game | `Game`: list of moves, gives the current `Position` | `chess-core` |
| Move | `Move(from, to)` | `chess-core` |
| Result | `Result`: `ONGOING`, `WHITE_WINS`, `BLACK_WINS`, `DRAW` | `chess-core` |

In the database there are two tables:

```
rooms (code, game_id, white_id, white_name, black_id, black_name, status)
games (id, moves)        -- moves is the text "e2e4 e7e5 ..."
```

## Hexagonal architecture of the server

```
game-service
├── architecture
│   ├── model        Player, Room, RoomStatus
│   ├── operations   CreateRoomOperation, JoinRoomOperation, ListRoomsOperation,
│   │                AddMoveOperation, CreateGameOperation, RetrieveGameOperation
│   ├── ports        GameStore, RoomStore, RoomNotifier, GameSerializer, GameDeserializer
│   └── Operation    common interface of the use cases (Input / Output)
└── infrastructure
    ├── Main         creates the adapters, connects them and defines the routes
    └── adapters
        ├── JavalinContextInput          HTTP request -> Operation.Input
        ├── persistence                  SqliteGameStore, SqliteRoomStore
        │                                (FileGameStore, InMemoryRoomStore)
        ├── notification                 WebSocketRoomNotifier
        └── serialization                MoveListGameSerializer
```

The domain (model and rules) is in `chess-core`. The use cases in `operations` only know the ports, never Javalin or SQLite. `Main` chooses the implementations. For example, the games were first saved in files (`FileGameStore`) and then in SQLite (`SqliteGameStore`), and the only change outside the new class was one line in `Main`.

## Hexagonal architecture of the client

```
chess-client
├── architecture
│   ├── model        Session, WaitingRoom, ChessServiceException
│   ├── ports        ChessService (server), BoardDisplay, ReplayDisplay (screens)
│   └── presenters   GamePresenter, ReplayPresenter
└── infrastructure
    ├── adapters     HttpChessService (HTTP + WebSocket)
    └── swing        SwingBoardDisplay, SwingReplayDisplay
```

The Swing windows are the input adapters, `ChessService` is the port to talk to the server and `HttpChessService` is its adapter. The presenters (MVP) have the logic and only know the ports, so they can be tested with fake classes.

## Patterns used

- **Command**: each use case of the server implements `Operation`.
- **Factory Method**: `Output.of` and `Output.error` in `Operation`.
- **Adapter**: `SqliteGameStore`, `SqliteRoomStore`, `WebSocketRoomNotifier`, `HttpChessService`, `SwingBoardDisplay`...
- **Observer**: `MoveValidator` observes `Game` before each move, and the clients subscribed by WebSocket receive the room events.
- **Iterator**: `Game` is iterable over its positions (used for the replay).
- **Composite**: `PieceMovementRule` groups the rules of every piece.
- **MVP**: presenters and display interfaces in the client.

## Verification

### Automated tests

```
mvn test
```

78 tests:

- `chess-core` (50): movement of each piece, castling, check, checkmate (fool's mate and scholar's mate), stalemate, captured pieces and move notation.
- `game-service` (18): the use cases with test doubles (`FakeGameStore`, `FakeRoomNotifier`, `InMemoryRoomStore`): create room, join, full room, missing room, turns, illegal move, player not in the room, checkmate closing the room.
- `chess-client` (10): the presenters with `FakeChessService`, `FakeBoardDisplay` and `FakeReplayDisplay`, without server or windows. This shows that the communication adapter can be replaced by a test double without changing the use case.

### Manual checks

Done with the server running, two clients and `curl.exe` on Windows:

| Check | Result |
| --- | --- |
| Create a room and join it from a second client | both windows show the same room and color |
| Make moves in one window | they appear in the other one without doing anything |
| Black tries to move first | `403 NOT_YOUR_TURN` |
| Pawn `e7` to `e4` | `400 ILLEGAL_MOVE` "The pawn cannot move from e7 to e4" |
| Join a room that doesn't exist | `404 ROOM_NOT_FOUND` |
| Join a room with two players | `409 ROOM_FULL` |
| Move with a `playerId` that is not in the room | `403 NOT_IN_ROOM` |
| Fool's mate (`f2f3 e7e5 g2g4 d8h4`) | both clients show "Checkmate! Black wins" |
| Restart the server and ask for the game with `GET /?id=` | the moves are still there |
| Restart the server and keep playing in an old room | the room is still there |

## Known limits

- Chess rules: en passant is not allowed, pawns don't promote, and there are no draws by repetition, fifty moves or agreement.
- Players are identified by the `playerId` the server gives when creating or joining; there are no accounts or passwords.
- If a player closes the window, the other one is not notified and the game stays open.
- The games don't store the date, only the moves and the state of the room.
- Two moves sent at exactly the same time are not synchronized; in practice it doesn't happen because only one player can move at each turn.
