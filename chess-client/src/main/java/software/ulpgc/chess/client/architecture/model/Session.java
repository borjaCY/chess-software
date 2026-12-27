package software.ulpgc.chess.client.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;

public record Session(String roomCode, String gameId, String playerId, Color color) {
}
