import analysis.TerritoryAnalyzer;
import analysis.TerritoryResult;
import analysis.TerritoryType;

import model.Board;
import model.Position;
import model.Player;

public class TerritoryAnalyzerTest {

    public static void main(String[] args) {

        Board board = new Board();

        TerritoryAnalyzer analyzer =
                new TerritoryAnalyzer();

        TerritoryResult result =
                analyzer.analyze(board);

        check(
                result.getTotalEmptyCells() == 92,
                "Total Empty Cells"
        );

        check(
                result.getWhiteTerritory()
                        == result.getBlackTerritory(),
                "Initial Territory Symmetry"
        );

        check(
                result.getAdvantage(Player.WHITE) == 0,
                "Initial Advantage"
        );

        check(
                result.getTerritory(new Position(6, 0))
                        == TerritoryType.OCCUPIED,
                "Occupied Cell"
        );

        Position blocked = new Position(5, 5);

        board.blockCell(blocked);

        result = analyzer.analyze(board);

        check(
                result.getTotalEmptyCells() == 91,
                "Updated Empty Cells"
        );

        check(
                result.getTerritory(blocked)
                        == TerritoryType.OCCUPIED,
                "Blocked Cell"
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