package software.ulpgc.chess.architecture.model;

public interface Observer {
    void check(Position position, Move move) throws MoveException;
}
