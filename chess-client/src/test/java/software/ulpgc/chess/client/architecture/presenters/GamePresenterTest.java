package software.ulpgc.chess.client.architecture.presenters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.client.architecture.model.Session;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GamePresenterTest {
    private final FakeChessService service = new FakeChessService();
    private final FakeBoardDisplay display = new FakeBoardDisplay();
    private final Session session = new Session("ABC123", "game-1", "white", Color.White);

    @Test
    void the_starting_position_is_shown() {
        new GamePresenter(service, display, session);
        assertEquals(Position.starting(), display.shown);
        assertEquals(Color.White, display.side);
    }

    @Test
    void a_move_made_on_the_board_is_sent_and_shown() {
        new GamePresenter(service, display, session);
        display.listener.move("e2", "e4");
        assertEquals("e2e4", service.moves);
        assertEquals(Optional.of(Piece.WhitePawn), display.shown.board().pieceAt(Square.at("e4")));
    }
}
