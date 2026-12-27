package logic;

import model.Board;
import model.Position;
import model.CellType;

public class ArrowValidator implements RayValidator {

    @Override
    public boolean isValid(Board board,
                           Position from,
                           Position to) {

        CellType cell = board.getCell(from);

        if (cell != CellType.WHITE_AMAZON &&
                cell != CellType.BLACK_AMAZON) {

            return false;
        }

        return RayPath.isClear(board, from, to);
    }
}