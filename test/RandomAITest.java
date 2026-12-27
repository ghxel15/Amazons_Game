import ai.AIStrategy;
import ai.AIFactory;
import ai.RandomAI;
import ai.HeuristicAI;
import ai.MinimaxAI;

import logic.MoveExecutor;

import model.Board;
import model.Move;
import model.Player;
import model.Difficulty;
import model.CellType;

public class RandomAITest {

    public static void main(String[] args) {

        Board board = new Board();

        AIStrategy ai =
                AIFactory.createAI(Difficulty.EASY);

        check(
                ai instanceof RandomAI,
                "Easy Strategy"
        );

        check(
                AIFactory.createAI(Difficulty.MEDIUM)
                        instanceof HeuristicAI,
                "Medium Strategy"
        );

        check(
                AIFactory.createAI(Difficulty.HARD)
                        instanceof MinimaxAI,
                "Hard Strategy"
        );

        Move move = ai.chooseMove(board, Player.BLACK);

        check(move != null, "Random Move Generated");

        check(
                move.getPlayer() == Player.BLACK,
                "Correct Player"
        );

        MoveExecutor executor = new MoveExecutor();

        Board nextBoard = executor.execute(board, move);

        check(
                nextBoard.getCell(move.getTo())
                        == CellType.BLACK_AMAZON,
                "Valid Amazon Movement"
        );

        check(
                nextBoard.getCell(move.getArrow())
                        == CellType.BLOCKED,
                "Valid Arrow Placement"
        );

        System.out.println("ALL TESTS PASSED");
    }

    private static void check(boolean condition,
                              String name) {

        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }

        System.out.println("PASS: " + name);
    }
}