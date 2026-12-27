package software.ulpgc.chess.client;

import software.ulpgc.chess.client.architecture.model.ChessServiceException;
import software.ulpgc.chess.client.architecture.model.Session;
import software.ulpgc.chess.client.architecture.ports.ChessService;
import software.ulpgc.chess.client.architecture.presenters.GamePresenter;
import software.ulpgc.chess.client.architecture.presenters.ReplayPresenter;
import software.ulpgc.chess.client.infrastructure.adapters.HttpChessService;
import software.ulpgc.chess.client.infrastructure.swing.SwingBoardDisplay;
import software.ulpgc.chess.client.infrastructure.swing.SwingReplayDisplay;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Component;

public class Main {
    private static final ChessService service = new HttpChessService(setting("CHESS_SERVER", "http://localhost:8080"));

    static void main() {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        String name = JOptionPane.showInputDialog("Your name");
        if (name == null || name.isBlank()) System.exit(0);
        play(name);
    }

    private static void play(String name) {
        String code = JOptionPane.showInputDialog("Room code to join (leave empty to create a new room)");
        if (code == null) System.exit(0);
        try {
            Session session = code.isBlank() ? service.createRoom(name) : service.joinRoom(code.trim().toUpperCase(), name);
            open(name, session);
        } catch (ChessServiceException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            play(name);
        }
    }

    private static void open(String name, Session session) {
        JFrame frame = new JFrame("Chess - " + name + " (" + session.color() + ") - Room " + session.roomCode());
        SwingBoardDisplay display = new SwingBoardDisplay();
        display.onPlayAgain(() -> {
            frame.dispose();
            play(name);
        });
        display.onReplay(() -> {
            frame.dispose();
            replay(name, session);
        });
        new GamePresenter(service, display, session);
        show(frame, display);
    }

    private static void replay(String name, Session session) {
        JFrame frame = new JFrame("Replay - Room " + session.roomCode());
        SwingReplayDisplay display = new SwingReplayDisplay();
        display.onNewGame(() -> {
            frame.dispose();
            play(name);
        });
        new ReplayPresenter(service, display, session.gameId(), session.color());
        show(frame, display);
    }

    private static void show(JFrame frame, Component content) {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(content);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static String setting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
