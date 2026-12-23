package software.ulpgc.chess.architecture.model;

public record Room(String gameID, String code, Player whitePlayer, Player blackPlayer, RoomStatus status) {
    public boolean isFull() {
        return blackPlayer != null ;
    }
}
