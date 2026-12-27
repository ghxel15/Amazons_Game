package analysis;

import model.Board;
import model.Position;
import model.Player;

public class TerritoryResult {

    private final TerritoryType[][] territories;

    private final int whiteTerritory;
    private final int blackTerritory;
    private final int contestedTerritory;
    private final int unreachableTerritory;

    public TerritoryResult(
            TerritoryType[][] territories) {

        this.territories =
                new TerritoryType[Board.SIZE][Board.SIZE];

        int white = 0;
        int black = 0;
        int contested = 0;
        int unreachable = 0;

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                TerritoryType type =
                        territories[row][col];

                this.territories[row][col] = type;

                switch (type) {

                    case WHITE:
                        white++;
                        break;

                    case BLACK:
                        black++;
                        break;

                    case CONTESTED:
                        contested++;
                        break;

                    case UNREACHABLE:
                        unreachable++;
                        break;

                    case OCCUPIED:
                        break;
                }
            }
        }

        whiteTerritory = white;
        blackTerritory = black;
        contestedTerritory = contested;
        unreachableTerritory = unreachable;
    }

    public TerritoryType getTerritory(
            Position position) {

        return territories[position.getRow()]
                [position.getCol()];
    }

    public int getWhiteTerritory() {
        return whiteTerritory;
    }

    public int getBlackTerritory() {
        return blackTerritory;
    }

    public int getContestedTerritory() {
        return contestedTerritory;
    }

    public int getUnreachableTerritory() {
        return unreachableTerritory;
    }

    public int getTerritoryScore(Player player) {

        return player == Player.WHITE
                ? whiteTerritory
                : blackTerritory;
    }

    public int getAdvantage(Player player) {

        return getTerritoryScore(player)
                - getTerritoryScore(
                player.getOpponent()
        );
    }

    public int getTotalEmptyCells() {

        return whiteTerritory
                + blackTerritory
                + contestedTerritory
                + unreachableTerritory;
    }
}