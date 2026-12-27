import logic.Game;
import logic.TurnPhase;
import logic.MoveAmazonPhase;
import logic.ShootArrowPhase;

import model.Player;
import model.Position;

public class TurnPhaseTest {

    public static void main(String[] args) {

        Game game = new Game();

        TurnPhase phase = game.getCurrentPhase();

        check(
                phase instanceof MoveAmazonPhase,
                "Initial Phase"
        );

        check(
                phase.nextPhase() instanceof ShootArrowPhase,
                "Next Phase"
        );

        check(
                !game.shootArrow(new Position(5, 0)),
                "Arrow Before Movement Rejected"
        );

        check(
                !game.selectAmazon(new Position(0, 3)),
                "Opponent Selection Rejected"
        );

        check(
                game.selectAmazon(new Position(6, 0)),
                "White Amazon Selected"
        );

        check(
                game.moveAmazon(new Position(6, 4)),
                "Amazon Moved"
        );

        check(
                game.getCurrentPhase()
                        instanceof ShootArrowPhase,
                "Arrow Phase Activated"
        );

        check(
                !game.selectAmazon(new Position(9, 3)),
                "Selection During Arrow Phase Rejected"
        );

        check(
                game.shootArrow(new Position(2, 4)),
                "Arrow Shot"
        );

        check(
                game.getCurrentPhase()
                        instanceof MoveAmazonPhase,
                "Movement Phase Restored"
        );

        check(
                game.getCurrentPlayer() == Player.BLACK,
                "Player Switched"
        );

        check(
                game.getMoveCount() == 1,
                "Move Recorded"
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