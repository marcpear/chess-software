package software.ulpgc.chess.architecture.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Game implements Iterable<Position> {
    private final List<Move> moves;
    private final List<Observer> observers;

    public Game() {
        this.moves = new ArrayList<>();
        this.observers = new ArrayList<>();
    }

    public Game add(Move move) throws MoveException {
        Position current = position();
        for (Observer observer : observers) observer.check(current, move);
        moves.add(move);
        return this;
    }

    public Game add(Observer observer) {
        this.observers.add(observer);
        return this;
    }

    @Override
    public Iterator<Position> iterator() {
        List<Position> positions = new ArrayList<>(List.of(Position.starting()));
        for (Move move : moves) positions.add(positions.getLast().next(move));
        return positions.iterator();
    }

    public List<Move> moves() {
        return List.copyOf(moves);
    }

    public Position position() {
        Position position = Position.starting();
        for (Move move : moves) position = position.next(move);
        return position;
    }

}
