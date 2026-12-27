package software.ulpgc.chess.client.architecture.presenters;

import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.client.architecture.ports.ReplayDisplay;

public class FakeReplayDisplay implements ReplayDisplay {
    public Position shown;
    public int move;
    public int total;
    public Navigation navigation;

    @Override
    public void show(Position position, Color side, int move, int total) {
        this.shown = position;
        this.move = move;
        this.total = total;
    }

    @Override
    public void on(Navigation navigation) {
        this.navigation = navigation;
    }
}
