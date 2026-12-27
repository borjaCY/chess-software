package software.ulpgc.chess.client.infrastructure.swing;

import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.client.architecture.ports.BoardDisplay;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.GlyphVector;
import java.util.Arrays;

public class SwingBoardDisplay extends JPanel implements BoardDisplay {
    private static final java.awt.Color LIGHT = new java.awt.Color(240, 217, 181);
    private static final java.awt.Color DARK = new java.awt.Color(181, 136, 99);
    private static final java.awt.Color SELECTED = new java.awt.Color(246, 246, 105);
    private static final String FONT = fontWithChessSymbols();
    private static final int STRIP = 48;

    private Position position = Position.starting();
    private Color side = Color.White;
    private Square selected;
    private MoveListener listener = (from, to) -> {};
    private Runnable playAgain = () -> {};
    private Runnable replay = () -> {};

    public SwingBoardDisplay() {
        setPreferredSize(new Dimension(640, 640 + 2 * STRIP));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                clicked(squareAtPixel(event.getX(), event.getY()));
            }
        });
    }

    @Override
    public void show(Position position, Color side) {
        SwingUtilities.invokeLater(() -> {
            this.position = position;
            this.side = side;
            repaint();
        });
    }

    @Override
    public void showMessage(String message) {
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, message));
    }

    @Override
    public void showGameOver(String message) {
        SwingUtilities.invokeLater(() -> {
            String[] options = {"Play again", "Watch replay", "Exit"};
            int choice = JOptionPane.showOptionDialog(this, message, "Game over",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
            if (choice == 0) playAgain.run();
            else if (choice == 1) replay.run();
            else System.exit(0);
        });
    }

    public void onPlayAgain(Runnable action) {
        this.playAgain = action;
    }

    public void onReplay(Runnable action) {
        this.replay = action;
    }

    @Override
    public void on(MoveListener listener) {
        this.listener = listener;
    }

    private void clicked(Square square) {
        if (square == null) return;
        if (selected == null) {
            if (position.board().pieceAt(square).isPresent()) selected = square;
        } else {
            Square from = selected;
            selected = null;
            if (!from.equals(square)) listener.move(from.value(), square.value());
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int size = squareSize();
        for (int row = 0; row < 8; row++)
            for (int column = 0; column < 8; column++)
                paintSquare(g, squareAt(row, column), column * size, STRIP + row * size, size);
        paintCaptured(g, side, 0);
        paintCaptured(g, side.opposite(), STRIP + 8 * size);
    }

    private void paintCaptured(Graphics2D g, Color owner, int y) {
        int x = 0;
        for (Piece piece : position.board().captured()) {
            if (piece.color() != owner) continue;
            paintPiece(g, piece, x, y, STRIP);
            x += STRIP * 2 / 3;
        }
    }

    private void paintSquare(Graphics2D g, Square square, int x, int y, int size) {
        g.setColor(square.equals(selected) ? SELECTED : (square.fileIndex() + square.rankIndex()) % 2 == 0 ? DARK : LIGHT);
        g.fillRect(x, y, size, size);
        position.board().pieceAt(square).ifPresent(piece -> paintPiece(g, piece, x, y, size));
    }

    private void paintPiece(Graphics2D g, Piece piece, int x, int y, int size) {
        Font font = new Font(FONT, Font.PLAIN, size * 4 / 5);
        GlyphVector glyph = font.createGlyphVector(g.getFontRenderContext(), String.valueOf(symbolOf(piece)));
        Shape shape = glyph.getOutline();
        double width = shape.getBounds2D().getWidth();
        double height = shape.getBounds2D().getHeight();
        g.translate(x + (size - width) / 2 - shape.getBounds2D().getX(), y + (size - height) / 2 - shape.getBounds2D().getY());
        g.setColor(piece.isWhite() ? java.awt.Color.WHITE : java.awt.Color.BLACK);
        g.fill(shape);
        g.setColor(java.awt.Color.BLACK);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(shape);
        g.translate(-(x + (size - width) / 2 - shape.getBounds2D().getX()), -(y + (size - height) / 2 - shape.getBounds2D().getY()));
    }

    private static char symbolOf(Piece piece) {
        return (char) ('\u265A' + "KQRBNP".indexOf(Character.toUpperCase(piece.symbol())));
    }

    private Square squareAt(int row, int column) {
        return side == Color.Black ? Square.at(7 - column, row) : Square.at(column, 7 - row);
    }

    private Square squareAtPixel(int x, int y) {
        int size = squareSize();
        int boardY = y - STRIP;
        if (x >= size * 8 || boardY < 0 || boardY >= size * 8) return null;
        return squareAt(boardY / size, x / size);
    }

    private int squareSize() {
        return Math.min(getWidth(), getHeight() - 2 * STRIP) / 8;
    }

    private static String fontWithChessSymbols() {
        String[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        return Arrays.asList(fonts).contains("Segoe UI Symbol") ? "Segoe UI Symbol" : Font.SERIF;
    }
}
