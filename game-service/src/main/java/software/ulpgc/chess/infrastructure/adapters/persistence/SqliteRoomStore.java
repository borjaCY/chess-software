package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteRoomStore implements RoomStore {
    private final String url;

    public SqliteRoomStore(String url) {
        this.url = url;
        createTable();
    }

    @Override
    public Optional<Room> find(String code) {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM rooms WHERE code = ?")) {
            statement.setString(1, code);
            ResultSet result = statement.executeQuery();
            if (!result.next()) return Optional.empty();
            return Optional.of(roomFrom(result));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void save(Room room) {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO rooms (code, game_id, white_id, white_name, black_id, black_name, status) VALUES (?, ?, ?, ?, ?, ?, ?) " +
                             "ON CONFLICT(code) DO UPDATE SET black_id = excluded.black_id, black_name = excluded.black_name, status = excluded.status")) {
            statement.setString(1, room.code());
            statement.setString(2, room.gameId());
            statement.setString(3, room.whitePlayer().id());
            statement.setString(4, room.whitePlayer().name());
            statement.setString(5, room.isFull() ? room.blackPlayer().id() : null);
            statement.setString(6, room.isFull() ? room.blackPlayer().name() : null);
            statement.setString(7, room.status().name());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Room> waitingRooms() {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM rooms WHERE status = ?")) {
            statement.setString(1, RoomStatus.WAITING.name());
            ResultSet result = statement.executeQuery();
            List<Room> rooms = new ArrayList<>();
            while (result.next()) rooms.add(roomFrom(result));
            return rooms;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static Room roomFrom(ResultSet result) throws SQLException {
        Player white = new Player(result.getString("white_id"), result.getString("white_name"));
        String blackId = result.getString("black_id");
        Player black = blackId == null ? null : new Player(blackId, result.getString("black_name"));
        return new Room(result.getString("game_id"), result.getString("code"), white, black, RoomStatus.valueOf(result.getString("status")));
    }

    private void createTable() {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(
                     "CREATE TABLE IF NOT EXISTS rooms (code TEXT PRIMARY KEY, game_id TEXT NOT NULL, white_id TEXT NOT NULL, " +
                             "white_name TEXT NOT NULL, black_id TEXT, black_name TEXT, status TEXT NOT NULL)")) {
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}