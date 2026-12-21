package software.ulpgc.chess.architecture.model;

public interface CastlingRights {
    boolean whiteCanCastleByKingSide();
    boolean whiteCanCastleByQueenSide();
    boolean blackCanCastleByKingSide();
    boolean blackCanCastleByQueenSide();
}
