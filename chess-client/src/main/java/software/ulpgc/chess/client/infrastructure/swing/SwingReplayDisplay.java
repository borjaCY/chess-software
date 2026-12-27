package software.ulpgc.chess.client.infrastructure.swing;

import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.client.architecture.ports.ReplayDisplay;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;

public class SwingReplayDisplay extends JPanel implements ReplayDisplay {
    private final SwingBoardDisplay board = new SwingBoardDisplay();
    private final JLabel counter = new JLabel();
    private Navigation navigation;
    private Runnable newGame = () -> {};

    public SwingReplayDisplay() {
        super(new BorderLayout());
        add(board, BorderLayout.CENTER);
        add(controls(), BorderLayout.SOUTH);
    }

    @Override
    public void show(Position position, Color side, int move, int total) {
        board.show(position, side);
        SwingUtilities.invokeLater(() -> counter.setText("Move " + move + " / " + total));
    }

    @Override
    public void on(Navigation navigation) {
        this.navigation = navigation;
    }

    public void onNewGame(Runnable action) {
        this.newGame = action;
    }

    private JPanel controls() {
        JPanel panel = new JPanel();
        panel.add(button("|<", () -> navigation.first()));
        panel.add(button("<", () -> navigation.previous()));
        panel.add(counter);
        panel.add(button(">", () -> navigation.next()));
        panel.add(button(">|", () -> navigation.last()));
        panel.add(button("New game", () -> newGame.run()));
        return panel;
    }

    private static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> action.run());
        return button;
    }
}
