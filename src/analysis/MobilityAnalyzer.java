package analysis;

import logic.MovementValidator;
import model.Board;
import model.Player;
import model.Position;

public class MobilityAnalyzer {

    private final MovementValidator movementValidator =
            new MovementValidator();

    public int calculateMobility(
            Board board, Player player) {

        int mobility = 0;

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position position =
                        new Position(row, col);

                if (board.belongsTo(position, player)) {

                    mobility += movementValidator
                            .getValidMoves(board, position)
                            .size();
                }
            }
        }

        return mobility;
    }

    public int countTrappedAmazons(
            Board board, Player player) {

        int trapped = 0;

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position position =
                        new Position(row, col);

                if (board.belongsTo(position, player)) {

                    if (movementValidator
                            .getValidMoves(board, position)
                            .isEmpty()) {

                        trapped++;
                    }
                }
            }
        }

        return trapped;
    }
}