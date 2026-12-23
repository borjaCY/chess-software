package software.ulpgc.chess.architecture.model;

public interface Observer {
    // Game avisa con la posición actual y el movimiento que se quiere hacer.
    // Si el observador no está de acuerdo, lanza MoveException y el movimiento no se añade.
    void check(Position position, Move move) throws MoveException;
}
