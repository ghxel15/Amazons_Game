import ai.MinimaxAI;
import ai.AIFactory;
import ai.BoardEvaluator;

import logic.MoveExecutor;

import model.Board;
import model.Move;
import model.Player;
import model.Position;
import model.CellType;
import model.Difficulty;

public class MinimaxAITest {

    public static void main(String[] args) {

        Board board = new Board();

        Board originalBoard = new Board(board);

        MinimaxAI ai = new MinimaxAI();

        MoveExecutor executor =
                new MoveExecutor();

        BoardEvaluator evaluator =
                new BoardEvaluator();

        long start = System.currentTimeMillis();

        Move move = ai.chooseMove(
                board, Player.BLACK
        );

        long duration =
                System.currentTimeMillis() - start;

        if (move == null) {

            throw new AssertionError(
                    "AI did not generate a move."
            );
        }

        if (move.getPlayer() != Player.BLACK) {

            throw new AssertionError(
                    "Incorrect player."
            );
        }

        Board nextBoard =
                executor.execute(board, move);

        if (nextBoard.getCell(move.getTo())
                != CellType.BLACK_AMAZON) {

            throw new AssertionError(
                    "Amazon movement failed."
            );
        }

        if (nextBoard.getCell(move.getArrow())
                != CellType.BLOCKED) {

            throw new AssertionError(
                    "Arrow placement failed."
            );
        }

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position position =
                        new Position(row, col);

                if (board.getCell(position)
                        != originalBoard.getCell(position)) {

                    throw new AssertionError(
                            "Original board was modified."
                    );
                }
            }
        }

        if (!(AIFactory.createAI(Difficulty.HARD)
                instanceof MinimaxAI)) {

            throw new AssertionError(
                    "Incorrect AI strategy."
            );
        }

        System.out.println("AI: " + ai.getName());

        System.out.println("Selected move: " + move);

        System.out.println(
                "Board score: " +
                        evaluator.evaluate(
                                nextBoard, Player.BLACK
                        )
        );

        System.out.println("Time: " + duration + " ms");

        System.out.println("ALL TESTS PASSED");
    }
}