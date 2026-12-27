package software.ulpgc.chess.client.architecture.presenters;

import software.ulpgc.chess.architecture.model.MoveNotation;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.client.architecture.ports.ChessService;
import software.ulpgc.chess.client.architecture.ports.ReplayDisplay;

import java.util.ArrayList;
import java.util.List;

public class ReplayPresenter {
    private final ReplayDisplay display;
    private final Color side;
    private final List<Position> positions = new ArrayList<>();
    private int current;

    public ReplayPresenter(ChessService service, ReplayDisplay display, String gameId, Color side) {
        this.display = display;
        this.side = side;
        for (Position position : MoveNotation.parse(service.moves(gameId))) positions.add(position);
        display.on(new ReplayDisplay.Navigation() {
            @Override
            public void first() {
                go(0);
            }

            @Override
            public void previous() {
                go(current - 1);
            }

            @Override
            public void next() {
                go(current + 1);
            }

            @Override
            public void last() {
                go(positions.size() - 1);
            }
        });
        go(0);
    }

    private void go(int move) {
        current = Math.max(0, Math.min(move, positions.size() - 1));
        display.show(positions.get(current), side, current, positions.size() - 1);
    }
}
