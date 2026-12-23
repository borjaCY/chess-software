package software.ulpgc.chess.architecture.model;

public record Room(String gameId, String code, Player whitePlayer, Player blackPlayer, RoomStatus status) {
    public boolean isFull() {
        return blackPlayer != null ;
    }
}
