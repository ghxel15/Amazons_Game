import model.Board;
import model.CellType;
import model.Position;
import model.Player;

public class BoardTest {

    public static void main(String[] args) {

        Board board = new Board();

        int white = 0;
        int black = 0;
        int empty = 0;

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position position = new Position(row, col);

                CellType cell = board.getCell(position);

                if (cell == CellType.WHITE_AMAZON) {
                    white++;
                }

                if (cell == CellType.BLACK_AMAZON) {
                    black++;
                }

                if (cell == CellType.EMPTY) {
                    empty++;
                }
            }
        }

        check(Board.SIZE == 10, "Board Size");
        check(white == 4, "White Amazons");
        check(black == 4, "Black Amazons");
        check(empty == 92, "Empty Cells");

        Position from = new Position(6, 0);
        Position to = new Position(6, 1);

        Board copy = new Board(board);

        copy.moveAmazon(from, to);

        check(
                board.belongsTo(from, Player.WHITE),
                "Original Board Preserved"
        );

        check(
                copy.belongsTo(to, Player.WHITE),
                "Board Copy Movement"
        );

        boolean rejected = false;

        try {
            new Position(-1, 0);
        } catch (IllegalArgumentException e) {
            rejected = true;
        }

        check(rejected, "Invalid Position Rejected");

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