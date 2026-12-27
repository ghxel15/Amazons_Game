import ai.HeuristicAI;
import ai.BoardEvaluator;

import logic.MoveExecutor;

import model.Board;
import model.CellType;
import model.Move;
import model.Player;
import model.Position;

public class HeuristicAITest {

    public static void main(String[] args) {

        Board board = new Board();
        Board originalBoard = new Board(board);

        HeuristicAI ai = new HeuristicAI();

        BoardEvaluator evaluator =
                new BoardEvaluator();

        MoveExecutor executor =
                new MoveExecutor();

        int initialScore =
                evaluator.evaluate(board, Player.BLACK);

        long start = System.currentTimeMillis();

        Move move = ai.chooseMove(board, Player.BLACK);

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

        Board nextBoard = executor.execute(board, move);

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

        if (nextBoard.getCell(move.getFrom())
                != (move.getFrom().equals(move.getArrow())
                ? CellType.BLOCKED : CellType.EMPTY)) {

            throw new AssertionError(
                    "Source cell is incorrect."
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

        int finalScore =
                evaluator.evaluate(nextBoard, Player.BLACK);

        System.out.println("AI: " + ai.getName());

        System.out.println("Selected move: " + move);

        System.out.println("Initial score: " + initialScore);

        System.out.println("Final score: " + finalScore);

        System.out.println("Time: " + duration + " ms");

        System.out.println("ALL TESTS PASSED");
    }
}