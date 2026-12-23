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

    // Cada regla va con el mensaje que se da si no se cumple. Se comprueban en este orden.
    private record Check(Rule rule, Function<Move, String> message) {}

    // Las reglas dependen de la posición, así que se crean para la posición que toca en cada momento.
    private List<Check> checksFor(Position position) {
        return List.of(
            new Check(new DifferentSquareRule(),
                    move -> "El origen y el destino son la misma casilla"),
            new Check(new MovingPieceExistsRule(position),
                    move -> noPieceToMoveMessage(position, move)),
            new Check(new OpponentCaptureRule(position),
                    move -> "No puedes capturar tu propia pieza en " + move.to().value()),
            new Check(new PieceMovementRule(position),
                    move -> nameOf(position.board().pieceAt(move.from()).orElseThrow()) +
                            " no puede moverse de " + move.from().value() + " a " + move.to().value())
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
        if (piece.isEmpty()) return "No hay ninguna pieza en " + move.from().value();
        return "Le toca mover a las " + nameOf(position.state().side());
    }

    private static String nameOf(Color color) {
        return color == Color.White ? "blancas" : "negras";
    }

    private static String nameOf(Piece piece) {
        if (piece.isPawn()) return "El peón";
        if (piece.isKnight()) return "El caballo";
        if (piece.isBishop()) return "El alfil";
        if (piece.isRook()) return "La torre";
        if (piece.isQueen()) return "La dama";
        return "El rey";
    }
}
