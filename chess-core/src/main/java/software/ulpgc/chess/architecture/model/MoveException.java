package software.ulpgc.chess.architecture.model;

public class MoveException extends RuntimeException {
    public MoveException(String message) {
        super(message);
    }
}
