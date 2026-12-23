package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRoomStore implements RoomStore {
    private final Map<String, Room> rooms = new HashMap<>();

    @Override
    public Optional<Room> find(String code) {
        return Optional.ofNullable(rooms.get(code));
    }

    @Override
    public void save(Room room) {
        rooms.put(room.code(), room);
    }

    @Override
    public List<Room> waitingRooms() {
        return rooms.values().stream()
                .filter(r-> r.status() == RoomStatus.WAITING)
                .toList();
    }
}
