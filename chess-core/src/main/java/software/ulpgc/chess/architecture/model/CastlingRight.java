package software.ulpgc.chess.architecture.model;

import java.util.Set;

public enum CastlingRight {
    WHITE_KING_SIDE, WHITE_QUEEN_SIDE,
    BLACK_KING_SIDE, BLACK_QUEEN_SIDE;

    public static Set<CastlingRight> all() {
        return Set.of(
                WHITE_KING_SIDE, WHITE_QUEEN_SIDE,
                BLACK_KING_SIDE, BLACK_QUEEN_SIDE
        );
    }
}
