import logic.Game;
import logic.MoveGenerator;

import model.Board;
import model.Move;
import model.Player;

import java.util.List;
import java.util.Random;

public class GameOverTest {

    public static void main(String[] args) {

        Game game = new Game();

        MoveGenerator generator =
                new MoveGenerator();

        Random random = new Random(42);

        int turns = 0;

        while (!game.isGameOver() && turns < 92) {

            Board board = game.getBoard();

            Player player = game.getCurrentPlayer();

            List<Move> moves =
                    generator.generateMoves(board, player);

            check(
                    !moves.isEmpty(),
                    "Legal Moves Available"
            );

            Move move = moves.get(
                    random.nextInt(moves.size())
            );

            check(
                    game.applyMove(move),
                    "Valid Turn"
            );

            turns++;
        }

        check(
                game.isGameOver(),
                "Game Over Detected"
        );

        check(
                game.getWinner() != null,
                "Winner Detected"
        );

        check(
                game.getWinner()
                        == game.getCurrentPlayer()
                        .getOpponent(),
                "Correct Winner"
        );

        check(
                !game.hasLegalMoves(
                        game.getCurrentPlayer()
                ),
                "Losing Player Has No Legal Moves"
        );

        check(
                game.undo(),
                "Undo After Game Over"
        );

        check(
                !game.isGameOver(),
                "Game Reopened"
        );

        check(
                game.redo(),
                "Redo After Game Over"
        );

        check(
                game.isGameOver(),
                "Game Over Restored"
        );

        System.out.println("Total Turns: " + turns);

        System.out.println("Winner: " + game.getWinner());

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