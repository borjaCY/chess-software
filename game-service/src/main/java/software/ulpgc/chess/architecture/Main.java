package software.ulpgc.chess.architecture;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.board.Square;

public class Main {
    static void main() {
        try {
            Game game = new Game()
                    .add(new Move(Square.at("a1"), Square.at("a2")));
        }
        catch (MoveException e) {

        }
    }
}
