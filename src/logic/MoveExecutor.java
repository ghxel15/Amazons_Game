package logic;

import model.Board;
import model.Move;

public class MoveExecutor {

    private final RayValidator movementValidator =
            new MovementValidator();

    private final RayValidator arrowValidator =
            new ArrowValidator();

    public Board execute(Board board, Move move) {

        // Check ownership
        if (!board.belongsTo(move.getFrom(),
                move.getPlayer())) {

            throw new IllegalArgumentException(
                    "Invalid Amazon selection"
            );
        }

        // Validate movement
        if (!movementValidator.isValid(
                board,
                move.getFrom(),
                move.getTo())) {

            throw new IllegalArgumentException(
                    "Invalid movement"
            );
        }

        // Create temporary board
        Board temporaryBoard = new Board(board);

        // Move the Amazon
        temporaryBoard.moveAmazon(
                move.getFrom(),
                move.getTo()
        );

        // Validate arrow
        if (!arrowValidator.isValid(
                temporaryBoard,
                move.getTo(),
                move.getArrow())) {

            throw new IllegalArgumentException(
                    "Invalid arrow"
            );
        }

        // Block the arrow destination
        temporaryBoard.blockCell(
                move.getArrow()
        );

        return temporaryBoard;
    }
}