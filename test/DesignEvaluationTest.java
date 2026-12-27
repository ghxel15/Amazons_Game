import ai.AIStrategy;

import logic.MoveExecutor;

import model.Board;
import model.Move;
import model.Player;
import model.CellType;
import model.Position;

public class DesignEvaluationTest {

    public static void main(String[] args) {

        AIStrategy strategy = new FirstLegalAI();

        Board board = new Board();

        Move move = strategy.chooseMove(
                board, Player.BLACK
        );

        check(
                move != null,
                "New Strategy Generates Move"
        );

        check(
                move.getPlayer() == Player.BLACK,
                "Correct Player"
        );

        MoveExecutor executor = new MoveExecutor();

        Board result = executor.execute(board, move);

        check(
                result.getCell(move.getTo())
                        == CellType.BLACK_AMAZON,
                "Existing Movement System Compatible"
        );

        check(
                result.getCell(move.getArrow())
                        == CellType.BLOCKED,
                "Existing Arrow System Compatible"
        );

        Board blockedBoard = new Board();

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position position = new Position(row, col);

                if (blockedBoard.isEmpty(position)) {

                    blockedBoard.blockCell(position);
                }
            }
        }

        check(
                strategy.chooseMove(
                        blockedBoard, Player.BLACK
                ) == null,
                "No Legal Move Handled"
        );

        System.out.println("Strategy: " + strategy.getName());

        System.out.println("DESIGN EVALUATION PASSED");
    }

    private static void check(boolean condition,
                              String name) {

        if (!condition) {

            throw new AssertionError("FAIL: " + name);
        }

        System.out.println("PASS: " + name);
    }
}