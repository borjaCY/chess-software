package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomStore {
    Optional<Room> find(String code);
    void save(Room room);
    List<Room> waitingRooms();
}
