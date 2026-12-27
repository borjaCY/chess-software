package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.piecemoves.BishopMovementRule;
import software.ulpgc.chess.architecture.domain.rules.piecemoves.KingMovementRule;
import software.ulpgc.chess.architecture.domain.rules.piecemoves.KnightMovementRule;
import software.ulpgc.chess.architecture.domain.rules.piecemoves.QueenMovementRule;
import software.ulpgc.chess.architecture.domain.rules.piecemoves.RookMovementRule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;

public class Attacks {
    private final Position position;
    private final List<Rule> rules;

    public Attacks(Position position) {
        this.position = position;
        this.rules = List.of(
                new KnightMovementRule(position),
                new BishopMovementRule(position),
                new RookMovementRule(position),
                new QueenMovementRule(position),
                new KingMovementRule(position));
    }

    public boolean isKingInCheck(Color side) {
        return position.board().find(Piece.of(side, 'K'))
                .map(king -> isAttacked(king, side.opposite()))
                .orElse(false);
    }

    public boolean isAttacked(Square square, Color attacker) {
        for (int file = 0; file < 8; file++)
            for (int rank = 0; rank < 8; rank++)
                if (attacks(Square.at(file, rank), square, attacker)) return true;
        return false;
    }

    private boolean attacks(Square from, Square target, Color attacker) {
        if (from.equals(target)) return false;
        return position.board().pieceAt(from)
                .filter(piece -> piece.color() == attacker)
                .map(piece -> piece.isPawn() ? pawnAttacks(piece, from, target) : pieceAttacks(new Move(from, target)))
                .orElse(false);
    }

    private static boolean pawnAttacks(Piece pawn, Square from, Square target) {
        int forward = pawn.isWhite() ? 1 : -1;
        return Math.abs(target.fileIndex() - from.fileIndex()) == 1 && target.rankIndex() - from.rankIndex() == forward;
    }

    private boolean pieceAttacks(Move move) {
        return rules.stream().anyMatch(rule -> rule.isLegal(move));
    }
}
