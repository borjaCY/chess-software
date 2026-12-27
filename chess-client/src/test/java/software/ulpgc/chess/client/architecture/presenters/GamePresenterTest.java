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


    @Test
    void a_rejected_move_shows_the_server_message(){
        service.rejection = "It is not your turn";
        new GamePresenter(service, display, session);
        display.listener.move("e2", "e4");
        assertTrue(display.messages.contains("It is not your turn"));
    }


    @Test
    void an_opponent_move_is_shown_when_it_arrives(){
        new GamePresenter(service, display, session);
        service.moves = "e2e4 e7e5";
        service.listener.on("MOVE_MADE", "{}");
        assertEquals(Optional.of(Piece.BlackPawn), display.shown.board().pieceAt(Square.at("e5")));
    }

    @Test
    void the_end_of_the_game_is_announced(){
        new GamePresenter(service, display, session);
        service.listener.on("GAME_OVER", "{\"result\":\"BLACK_WINS\"}");
        assertEquals("Checkmate! Black wins", display.gameOver);
    }
}
