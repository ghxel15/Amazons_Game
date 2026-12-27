package logic;
import java.util.ArrayList;
import java.util.List;
import model.Board;
import model.Position;
import model.CellType;

public class MovementValidator implements RayValidator {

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
    public List<Position> getValidMoves(Board board,
                                        Position from) {

        List<Position> validMoves = new ArrayList<>();

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position to = new Position(row, col);

                if (isValid(board, from, to)) {
                    validMoves.add(to);
                }
            }
        }

        return validMoves;
    }
}