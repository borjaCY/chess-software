package software.ulpgc.chess.architecture.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Game implements Iterable<Position> {
    private List<Move> moves;
    private List<Observer> observers;

    public Game() {
        this.observers = new ArrayList<>();
    }

    public Game add(Move move) throws MoveException {
        for (Observer observer : observers) observer.check(move);
        moves.add(move);
        return this;
    }

    public Game add(Observer observer) {
        this.observers.add(observer);
        return this;
    }

    @Override
    public Iterator<Position> iterator() {
        return null;
    }

    public Position position() {
        return null;
    }
}
