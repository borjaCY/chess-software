package software.ulpgc.chess.client.architecture.presenters;

import software.ulpgc.chess.architecture.model.MoveNotation;
import software.ulpgc.chess.client.architecture.model.ChessServiceException;
import software.ulpgc.chess.client.architecture.model.Session;
import software.ulpgc.chess.client.architecture.ports.BoardDisplay;
import software.ulpgc.chess.client.architecture.ports.ChessService;

public class GamePresenter {
    private final ChessService service;
    private final BoardDisplay display;
    private final Session session;

    public GamePresenter(ChessService service, BoardDisplay display, Session session) {
        this.service = service;
        this.display = display;
        this.session = session;
        display.on(this::move);
        service.listen(session.roomCode(), this::onEvent);
        refresh();
    }

    private void move(String from, String to) {
        try {
            service.move(session, from, to);
        } catch (ChessServiceException e) {
            display.showMessage(e.getMessage());
        }
        refresh();
    }

    private void onEvent(String event, String details) {
        refresh();
        if (event.equals("PLAYER_JOINED")) display.showMessage("Your opponent has joined");
        if (event.equals("GAME_OVER")) display.showGameOver(gameOverMessage(details));
    }

    private static String gameOverMessage(String details) {
        if (details.contains("WHITE_WINS")) return "Checkmate! White wins";
        if (details.contains("BLACK_WINS")) return "Checkmate! Black wins";
        return "Stalemate! The game is a draw";
    }

    private void refresh() {
        display.show(MoveNotation.parse(service.moves(session.gameId())).position(), session.color());
    }
}
