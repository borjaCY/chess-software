package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RefereeTest {
    private final Referee referee = new Referee();

    private static Game play(String moves) {
        Game game = new Game().add(new MoveValidator());
        for (String move : moves.split(" ")) game.add(move(move));
        return game;
    }

    private static Move move(String move) {
        return new Move(Square.at(move.substring(0, 2)), Square.at(move.substring(2, 4)));
    }

    @Test
    void a_new_game_is_ongoing() {
        assertEquals(Result.ONGOING, referee.resultOf(new Game().position()));
    }

    @Test
    void fools_mate_is_won_by_black() {
        Game game = play("f2f3 e7e5 g2g4 d8h4");
        assertEquals(Result.BLACK_WINS, referee.resultOf(game.position()));
    }

    @Test
    void scholars_mate_is_won_by_white() {
        Game game = play("e2e4 e7e5 d1h5 b8c6 f1c4 g8f6 h5f7");
        assertEquals(Result.WHITE_WINS, referee.resultOf(game.position()));
    }

    @Test
    void a_stalemate_is_a_draw() {
        Game game = play("e2e3 a7a5 d1h5 a8a6 h5a5 h7h5 h2h4 a6h6 a5c7 f7f6 c7d7 e8f7 d7b7 d8d3 b7b8 d3h7 b8c8 f7g6 c8e6");
        assertEquals(Result.DRAW, referee.resultOf(game.position()));
    }

    @Test
    void a_check_must_be_answered() {
        Game game = play("e2e4 f7f6 d1h5");
        assertThrows(MoveException.class, () -> game.add(move("a7a6")));
        game.add(move("g7g6"));
        assertEquals(Result.ONGOING, referee.resultOf(game.position()));
    }

    @Test
    void the_king_cannot_move_into_check() {
        Game game = play("e2e4 e7e5 e1e2 d8g5");
        assertThrows(MoveException.class, () -> game.add(move("e2e3")));
    }
}
