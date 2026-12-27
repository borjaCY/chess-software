package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;
import java.util.stream.Collectors;

public final class MoveNotation {
    private MoveNotation() {
    }

    public static String format(List<Move> moves) {
        return moves.stream()
                .map(move -> move.from().value() + move.to().value())
                .collect(Collectors.joining(" "));
    }

    public static Game parse(String text) {
        Game game = new Game();
        for (String move : text.split(" ")) {
            if (move.isBlank()) continue;
            game.add(new Move(Square.at(move.substring(0, 2)), Square.at(move.substring(2, 4))));
        }
        return game;
    }
}
