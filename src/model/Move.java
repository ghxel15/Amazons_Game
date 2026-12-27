package model;
import java.util.Objects;
public class Move {

    private final Position from;
    private final Position to;
    private final Position arrow;
    private final Player player;

    public Move(Position from, Position to,
                Position arrow, Player player) {

        this.from = from;
        this.to = to;
        this.arrow = arrow;
        this.player = player;
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public Position getArrow() {
        return arrow;
    }

    public Player getPlayer() {
        return player;
    }
    @Override
    public String toString() {

        return player + ": " + from
                + " -> " + to
                + " | Arrow: " + arrow;
    }
}