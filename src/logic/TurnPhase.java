package logic;

import model.Board;
import model.Position;

import java.util.ArrayList;
import java.util.List;

public abstract class TurnPhase {

    protected final RayValidator validator;

    public TurnPhase(RayValidator validator) {
        this.validator = validator;
    }

    public abstract String getName();

    public abstract String getInstruction();

    public abstract TurnPhase nextPhase();

    public boolean isValid(Board board,
                           Position from,
                           Position to) {

        return validator.isValid(board, from, to);
    }

    public List<Position> getValidTargets(
            Board board, Position from) {

        List<Position> targets = new ArrayList<>();

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position to = new Position(row, col);

                if (isValid(board, from, to)) {
                    targets.add(to);
                }
            }
        }

        return targets;
    }
}