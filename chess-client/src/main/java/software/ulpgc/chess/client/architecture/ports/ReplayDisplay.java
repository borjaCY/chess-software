package software.ulpgc.chess.client.architecture.ports;

import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;

public interface ReplayDisplay {
    void show(Position position, Color side, int move, int total);
    void on(Navigation navigation);

    interface Navigation {
        void first();
        void previous();
        void next();
        void last();
    }
}
