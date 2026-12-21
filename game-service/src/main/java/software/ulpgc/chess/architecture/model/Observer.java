package software.ulpgc.chess.architecture.model;

public interface Observer {
    void check(Move move) throws MoveException;
}
