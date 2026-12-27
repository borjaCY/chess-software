# chess-software

Chess project for Software Engineering II (ULPGC). Two players can play a game online: one creates a room, the other joins with the room code, and the moves show up on both screens.

There is a server (Javalin) that keeps rooms and games, and a desktop client made with Swing.

<img src="docs/images/game.png" alt="Game seen from black" width="380">

## How to run it

You need JDK 26 and Maven.

1. Run `Main` in `game-service` (package `software.ulpgc.chess.infrastructure`). The server starts on port 8080 and creates a `chess.db` file.
2. Run `Main` in `chess-client`. Write your name and leave the room code empty to create a new room. The code appears in the window title.
3. Run the client again, write another name and the code of the room.

In IntelliJ you have to tick "Allow multiple instances" in the run configuration to open two clients.

## What it does

- Create and join rooms. Whoever creates the room plays white.
- The server checks every move: whose turn it is, how each piece moves, castling, and that you don't leave your king in check.
- Checkmate and stalemate end the game.
- When the opponent moves, your board updates by itself (WebSocket).
- Captured pieces are shown above and below the board.
- After a game you can play again or watch the replay.
- Everything is saved in SQLite, so restarting the server doesn't lose the rooms.

### Replay

This is the extra feature I added. When a game finishes you can go through it move by move with the buttons at the top.

<img src="docs/images/replay.png" alt="Replay window" width="320">

It works because `Game` is `Iterable<Position>`, so it can give every position of the game from the start.

## Project structure

The project has three Maven modules:

- `chess-core`: the chess model and rules. It doesn't depend on anything.
- `game-service`: the server. Depends on `chess-core`.
- `chess-client`: the Swing client. Depends on `chess-core`.

I moved the model and the rules to `chess-core` so the server and the client use the same code for the rules, and the client doesn't need the server as a dependency.

Both the server and the client use hexagonal architecture. Inside each one, `architecture` has the logic and the interfaces it needs (ports), and `infrastructure` has the implementations (Javalin, SQLite, WebSocket, Swing...). The logic only knows the interfaces, and `Main` is where the real classes are created and connected. For example, the games were first saved in files and later in SQLite, and the only change outside the new class was one line in `Main`.

In the client the screens follow MVP: `GamePresenter` and `ReplayPresenter` have the logic and talk to the Swing windows through the `BoardDisplay` and `ReplayDisplay` interfaces.

## Patterns used

- **Command**: each use case of the server implements `Operation`.
- **Factory Method**: `Output.of` and `Output.error` in `Operation`.
- **Adapter**: `SqliteGameStore`, `SqliteRoomStore`, `WebSocketRoomNotifier`, `HttpChessService`, `SwingBoardDisplay`...
- **Observer**: `MoveValidator` observes `Game` before each move, and the WebSocket clients receive the room events.
- **Iterator**: `Game` is iterable over its positions (used for the replay).
- **Composite**: `PieceMovementRule` groups the rules of every piece.

## Server endpoints

```
GET  /rooms                                  rooms waiting for a player
POST /rooms?playerName=Ana                   create a room
POST /rooms/{code}/join?playerName=Luis      join a room
POST /rooms/{code}/moves?playerId=..&from=e2&to=e4
GET  /?id={gameId}                           moves of a game ("e2e4 e7e5")
WS   /rooms/{code}/events                    PLAYER_JOINED, MOVE_MADE, GAME_OVER
```

The answers are JSON. When something goes wrong the server returns the error code and a message, for example `{"error":"NOT_YOUR_TURN","message":"It is not your turn"}` with status 403.

## Tests

```
mvn test
```

There are tests for the rules in `chess-core`, for the use cases in `game-service` and for the presenters in `chess-client`. The server and client tests use fake classes instead of the database, the network or the windows.

## Things that are not done

- En passant is not allowed.
- Pawns don't promote when they reach the last rank.
