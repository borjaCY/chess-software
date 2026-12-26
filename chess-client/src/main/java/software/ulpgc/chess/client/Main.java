package software.ulpgc.chess.client;

import software.ulpgc.chess.client.architecture.model.ChessServiceException;
import software.ulpgc.chess.client.architecture.model.Session;
import software.ulpgc.chess.client.architecture.ports.ChessService;
import software.ulpgc.chess.client.architecture.presenters.GamePresenter;
import software.ulpgc.chess.client.infrastructure.adapters.HttpChessService;
import software.ulpgc.chess.client.infrastructure.swing.SwingBoardDisplay;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    static void main() {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        ChessService service = new HttpChessService("http://localhost:8080");
        String name = JOptionPane.showInputDialog("Your name");
        if (name == null || name.isBlank()) return;
        String code = JOptionPane.showInputDialog("Room code to join (leave empty to create a new room)");
        if (code == null) return;
        try {
            Session session = code.isBlank() ? service.createRoom(name) : service.joinRoom(code.trim().toUpperCase(), name);
            SwingBoardDisplay display = new SwingBoardDisplay();
            new GamePresenter(service, display, session);
            JFrame frame = new JFrame("Chess - " + name + " (" + session.color() + ") - Room " + session.roomCode());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(display);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        } catch (ChessServiceException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }
}
