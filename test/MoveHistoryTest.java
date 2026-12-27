import logic.Game;

import model.Move;
import model.Player;
import model.Position;

public class MoveHistoryTest {

    public static void main(String[] args) {

        Game game = new Game();

        String initialState = game.getStateSignature();

        Move move = new Move(
                new Position(6, 0),
                new Position(6, 4),
                new Position(2, 4),
                Player.WHITE
        );

        check(!game.canUndo(), "Initial Undo Disabled");

        check(!game.canRedo(), "Initial Redo Disabled");

        check(game.applyMove(move), "Move Applied");

        String movedState = game.getStateSignature();

        check(game.canUndo(), "Undo Available");

        check(game.undo(), "Undo Executed");

        check(
                initialState.equals(game.getStateSignature()),
                "Initial State Restored"
        );

        check(game.canRedo(), "Redo Available");

        check(game.redo(), "Redo Executed");

        check(
                movedState.equals(game.getStateSignature()),
                "Move State Restored"
        );

        game.undo();

        Move differentMove = new Move(
                new Position(6, 0),
                new Position(6, 1),
                new Position(6, 0),
                Player.WHITE
        );

        check(
                game.applyMove(differentMove),
                "Different Move Applied"
        );

        check(
                !game.canRedo(),
                "Redo Cleared After New Move"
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