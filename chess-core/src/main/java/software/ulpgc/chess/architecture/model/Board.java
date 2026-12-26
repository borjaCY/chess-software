package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.chess.architecture.model.board.Piece.*;

public record Board(Map<Square, Piece> pieces) {
	public Board {
		pieces = Map.copyOf(pieces);
	}

	public static Board starting() {
		return new Board(Map.ofEntries(
				Map.entry(Square.at("a1"), WhiteRook),
				Map.entry(Square.at("b1"), WhiteKnight),
				Map.entry(Square.at("c1"), WhiteBishop),
				Map.entry(Square.at("d1"), WhiteQueen),
				Map.entry(Square.at("e1"), WhiteKing),
				Map.entry(Square.at("f1"), WhiteBishop),
				Map.entry(Square.at("g1"), WhiteKnight),
				Map.entry(Square.at("h1"), WhiteRook),
				Map.entry(Square.at("a2"), WhitePawn),
				Map.entry(Square.at("b2"), WhitePawn),
				Map.entry(Square.at("c2"), WhitePawn),
				Map.entry(Square.at("d2"), WhitePawn),
				Map.entry(Square.at("e2"), WhitePawn),
				Map.entry(Square.at("f2"), WhitePawn),
				Map.entry(Square.at("g2"), WhitePawn),
				Map.entry(Square.at("h2"), WhitePawn),
				Map.entry(Square.at("a7"), BlackPawn),
				Map.entry(Square.at("b7"), BlackPawn),
				Map.entry(Square.at("c7"), BlackPawn),
				Map.entry(Square.at("d7"), BlackPawn),
				Map.entry(Square.at("e7"), BlackPawn),
				Map.entry(Square.at("f7"), BlackPawn),
				Map.entry(Square.at("g7"), BlackPawn),
				Map.entry(Square.at("h7"), BlackPawn),
				Map.entry(Square.at("a8"), BlackRook),
				Map.entry(Square.at("b8"), BlackKnight),
				Map.entry(Square.at("c8"), BlackBishop),
				Map.entry(Square.at("d8"), BlackQueen),
				Map.entry(Square.at("e8"), BlackKing),
				Map.entry(Square.at("f8"), BlackBishop),
				Map.entry(Square.at("g8"), BlackKnight),
				Map.entry(Square.at("h8"), BlackRook)
		));
	}

	public List<Piece> captured() {
		List<Piece> missing = new ArrayList<>(starting().pieces().values());
		pieces.values().forEach(missing::remove);
		missing.sort(null);
		return List.copyOf(missing);
	}

	public Optional<Piece> pieceAt(Square square) {
		return Optional.ofNullable(pieces.get(square));
	}

	public Optional<Square> find(Piece piece) {
		return pieces.entrySet().stream()
				.filter(entry -> entry.getValue() == piece)
				.map(Map.Entry::getKey)
				.findFirst();
	}

	public Board next(Square from, Square to) {
		return next(from, to, pieceAt(from).orElse(null));
	}

	public Board next(Square from, Square to, Piece piece) {
		Map<Square, Piece> pieces = new HashMap<>(this.pieces);
		pieces.remove(from);
		pieces.put(to, piece);
		return new Board(pieces);
	}

	public boolean isPathClear(Square from, Square to) {
		Square next = from.towards(to);
		if (next.equals(to)) return true;
		return pieceAt(next).isEmpty() && isPathClear(next, to);
	}

	public Board with(Square square, Piece piece) {
		Map<Square, Piece> pieces = new HashMap<>(this.pieces);
		pieces.put(square, piece);
		return new Board(pieces);
	}

	public Board without(Square square) {
		Map<Square, Piece> pieces = new HashMap<>(this.pieces);
		pieces.remove(square);
		return new Board(pieces);
	}

}
