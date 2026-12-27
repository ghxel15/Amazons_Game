package logic;

import model.Board;
import model.Position;

public class RayPath {

    public static boolean isClear(Board board,
                                  Position from,
                                  Position to) {

        int rowDiff = to.getRow() - from.getRow();
        int colDiff = to.getCol() - from.getCol();

        // Same position
        if (rowDiff == 0 && colDiff == 0) {
            return false;
        }

        // Invalid direction
        if (rowDiff != 0 && colDiff != 0 &&
                Math.abs(rowDiff) != Math.abs(colDiff)) {

            return false;
        }

        int rowStep = Integer.signum(rowDiff);
        int colStep = Integer.signum(colDiff);

        int row = from.getRow() + rowStep;
        int col = from.getCol() + colStep;

        while (row != to.getRow() ||
                col != to.getCol()) {

            Position current = new Position(row, col);

            if (!board.isEmpty(current)) {
                return false;
            }

            row += rowStep;
            col += colStep;
        }

        return board.isEmpty(to);
    }
}