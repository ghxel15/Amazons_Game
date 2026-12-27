import logic.RayValidator;
import logic.MovementValidator;
import logic.ArrowValidator;

import model.Board;
import model.Position;

public class ValidatorTest {

    public static void main(String[] args) {

        Board board = new Board();

        RayValidator movement =
                new MovementValidator();

        RayValidator arrow =
                new ArrowValidator();

        Position from = new Position(6, 0);

        check(
                movement.isValid(
                        board, from, new Position(6, 4)
                ),
                "Horizontal Movement"
        );

        check(
                movement.isValid(
                        board, from, new Position(4, 0)
                ),
                "Vertical Movement"
        );

        check(
                movement.isValid(
                        board, from, new Position(4, 2)
                ),
                "Diagonal Movement"
        );

        check(
                !movement.isValid(
                        board, from, new Position(4, 1)
                ),
                "Invalid Direction"
        );

        check(
                !movement.isValid(board, from, from),
                "Same Position"
        );

        check(
                !movement.isValid(
                        board, from, new Position(3, 0)
                ),
                "Occupied Destination"
        );

        check(
                !movement.isValid(
                        board, from, new Position(2, 0)
                ),
                "Cannot Jump Over Amazon"
        );

        board.blockCell(new Position(6, 2));

        check(
                !movement.isValid(
                        board, from, new Position(6, 4)
                ),
                "Cannot Jump Over Arrow"
        );

        check(
                arrow.isValid(
                        board, from, new Position(5, 1)
                ),
                "Valid Arrow"
        );

        check(
                !arrow.isValid(
                        board, from, new Position(6, 4)
                ),
                "Blocked Arrow Path"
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