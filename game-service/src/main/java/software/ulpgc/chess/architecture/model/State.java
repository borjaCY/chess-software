package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;

import java.util.Set;

public record State(Color side, Set<CastlingRight> castlingRights) {

    public static State starting() {
        return new State(Color.White, CastlingRight.all());
    }
}
