package software.ulpgc.chess.client.architecture.presenters;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReplayPresenterTest {
    private final FakeChessService service = new FakeChessService();
    private final FakeReplayDisplay display = new FakeReplayDisplay();

    private void replay(String moves) {
        service.moves = moves;
        new ReplayPresenter(service, display, "game-1", Color.White);
    }

    @Test
    void the_replay_starts_at_the_beginning() {
        replay("e2e4 e7e5 g1f3");
        assertEquals(Position.starting(), display.shown);
        assertEquals(0, display.move);
        assertEquals(3, display.total);
    }

    @Test
    void next_shows_the_following_move() {
        replay("e2e4 e7e5 g1f3");
        display.navigation.next();
        assertEquals(1, display.move);
    }

    @Test
    void previous_at_the_beginning_stays_at_the_beginning(){
        replay("e2e4 e7e5 g1f3");
        display.navigation.previous();
        assertEquals(0, display.move);
    }

    @Test
    void last_shows_the_final_position(){
        replay("e2e4 e7e5 g1f3");
        display.navigation.last();
        assertEquals(3, display.move);
    }

    @Test
    void next_at_the_end_stays_at_the_end(){
        replay("e2e4 e7e5 g1f3");
        display.navigation.last();
        display.navigation.next();
        assertEquals(3, display.move);
    }

}
