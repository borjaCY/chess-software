package software.ulpgc.chess.client.architecture.presenters;

import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.client.architecture.ports.BoardDisplay;

import java.util.ArrayList;
import java.util.List;

public class FakeBoardDisplay implements BoardDisplay {
    public Position shown;
    public Color side;
    public final List<String> messages = new ArrayList<>();
    public String gameOver;
    public MoveListener listener;

    @Override
    public void show(Position position, Color side) {
        this.shown = position;
        this.side = side;
    }

    @Override
    public void showMessage(String message) {
        messages.add(message);
    }

    @Override
    public void showGameOver(String message) {
        gameOver = message;
    }

    @Override
    public void on(MoveListener listener) {
        this.listener = listener;
    }
}
