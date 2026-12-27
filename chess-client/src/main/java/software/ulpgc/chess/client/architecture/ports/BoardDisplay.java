package software.ulpgc.chess.client.architecture.ports;

import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;

public interface BoardDisplay {
    void show(Position position, Color side);
    void showMessage(String message);
    void showGameOver(String message);
    void on(MoveListener listener);

    interface MoveListener {
        void move(String from, String to);
    }
}
