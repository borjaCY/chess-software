package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.ports.GameStore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SqliteGameStore implements GameStore {
    private final String url;

    public SqliteGameStore(String url) {
        this.url = url;
        createTable();
    }

    @Override
    public String load(String id) {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement("SELECT moves FROM games WHERE id = ?")) {
            statement.setString(1, id);
            ResultSet result = statement.executeQuery();
            if (!result.next()) throw new IllegalArgumentException("Game " + id + " does not exist");
            return result.getString("moves");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void save(String id, String game) {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO games (id, moves) VALUES (?, ?) ON CONFLICT(id) DO UPDATE SET moves = excluded.moves")) {
            statement.setString(1, id);
            statement.setString(2, game);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void createTable() {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(
                     "CREATE TABLE IF NOT EXISTS games (id TEXT PRIMARY KEY, moves TEXT NOT NULL)")) {
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}