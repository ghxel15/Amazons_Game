package rendering;

import model.Position;
import model.CellType;

public class AnimationManager {

    public enum AnimationType {
        NONE,
        MOVEMENT,
        ARROW
    }

    private AnimationType type = AnimationType.NONE;

    private Position from;
    private Position to;

    private CellType movingPiece;

    private long startTime;
    private int duration;

    public void startMovement(Position from,
                              Position to,
                              CellType piece) {

        this.from = from;
        this.to = to;
        this.movingPiece = piece;

        type = AnimationType.MOVEMENT;

        duration = 350;
        startTime = System.nanoTime();
    }

    public void startArrow(Position from,
                           Position to) {

        this.from = from;
        this.to = to;

        type = AnimationType.ARROW;

        duration = 300;
        startTime = System.nanoTime();
    }

    public double getProgress() {

        if (type == AnimationType.NONE) {
            return 1.0;
        }

        double elapsed =
                (System.nanoTime() - startTime)
                        / 1_000_000.0;

        return Math.min(1.0, elapsed / duration);
    }

    public double getSmoothProgress() {

        double t = getProgress();

        return t * t * (3 - 2 * t);
    }

    public boolean isRunning() {

        return type != AnimationType.NONE
                && getProgress() < 1.0;
    }

    public void update() {

        if (getProgress() >= 1.0) {
            type = AnimationType.NONE;
        }
    }

    public void stop() {

        type = AnimationType.NONE;
    }

    public AnimationType getType() {
        return type;
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public CellType getMovingPiece() {
        return movingPiece;
    }
}