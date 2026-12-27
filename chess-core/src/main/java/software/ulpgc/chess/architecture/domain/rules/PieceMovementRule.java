package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.domain.rules.piecemoves.*;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import java.util.List;

public class PieceMovementRule implements Rule {
    private final Position position;
    private final List<Rule> standardRules;
    private final List<Rule> specialRules;

    @Override
    public boolean isLegal(Move move) {
        return isStandardLegal(move) || isSpecialLegal(move);
    }

    private boolean isSpecialLegal(Move move) {
        return specialRules.stream().anyMatch(r -> r.isLegal(move));
    }

    private boolean isStandardLegal(Move move) {
        return standardRules.stream().anyMatch(r -> r.isLegal(move));
    }

    public PieceMovementRule(Position position) {
        this.position = position;
        this.standardRules = standardRulesFor(position);
        this.specialRules = specialRulesFor(position);
    }

    private List<Rule> standardRulesFor(Position position) {
        return List.of(
                new PawnMovementRule(position),
                new KnightMovementRule(position),
                new BishopMovementRule(position),
                new RookMovementRule(position),
                new QueenMovementRule(position),
                new KingMovementRule(position)
        );

    }

    private List<Rule> specialRulesFor(Position position) {
        return List.of(
                new CastlingRule(position),
                new EnPassantRule(position)
        );
    }
}
