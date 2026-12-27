package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.*;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.Observer;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class MoveValidator implements Observer {

    private record Check(Rule rule, Function<Move, String> message) {}

    private List<Check> checksFor(Position position) {
        return List.of(
            new Check(new DifferentSquareRule(),
                    move -> "Origin and destination are the same square"),
            new Check(new MovingPieceExistsRule(position),
                    move -> noPieceToMoveMessage(position, move)),
            new Check(new OpponentCaptureRule(position),
                    move -> "You cannot capture your own piece on " + move.to().value()),
            new Check(new PieceMovementRule(position),
                    move -> nameOf(position.board().pieceAt(move.from()).orElseThrow()) +
                            " cannot move from " + move.from().value() + " to " + move.to().value()),
            new Check(new KingSafetyRule(position),
                    move -> "That move leaves your king in check")
        );
    }

    public boolean isLegal(Position position, Move move) {
        return firstFailedCheck(position, move).isEmpty();
    }

    @Override
    public void check(Position position, Move move) throws MoveException {
        Optional<Check> failed = firstFailedCheck(position, move);
        if (failed.isPresent()) throw new MoveException(failed.get().message().apply(move));
    }

    private Optional<Check> firstFailedCheck(Position position, Move move) {
        return checksFor(position).stream()
                .filter(check -> !check.rule().isLegal(move))
                .findFirst();
    }

    private static String noPieceToMoveMessage(Position position, Move move) {
        Optional<Piece> piece = position.board().pieceAt(move.from());
        if (piece.isEmpty()) return "There is no piece on " + move.from().value();
        return "It is " + nameOf(position.state().side()) + "'s turn";
    }

    private static String nameOf(Color color) {
        return color == Color.White ? "White" : "Black";
    }

    private static String nameOf(Piece piece) {
        if (piece.isPawn()) return "The pawn";
        if (piece.isKnight()) return "The knight";
        if (piece.isBishop()) return "The bishop";
        if (piece.isRook()) return "The rook";
        if (piece.isQueen()) return "The queen";
        return "The king";
    }
}
