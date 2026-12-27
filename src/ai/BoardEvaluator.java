package ai;

import analysis.MobilityAnalyzer;
import analysis.TerritoryAnalyzer;
import analysis.TerritoryResult;

import model.Board;
import model.Player;

public class BoardEvaluator {

    public static final int WIN_SCORE = 100000;

    private static final int TERRITORY_WEIGHT = 5;
    private static final int MOBILITY_WEIGHT = 2;
    private static final int TRAPPING_WEIGHT = 15;

    private final TerritoryAnalyzer territoryAnalyzer =
            new TerritoryAnalyzer();

    private final MobilityAnalyzer mobilityAnalyzer =
            new MobilityAnalyzer();

    public int evaluate(Board board, Player player) {

        return evaluate(
                board, player, player.getOpponent()
        );
    }

    public int evaluate(Board board,
                        Player player,
                        Player currentTurn) {

        Player opponent = player.getOpponent();

        int playerMobility =
                mobilityAnalyzer.calculateMobility(
                        board, player
                );

        int opponentMobility =
                mobilityAnalyzer.calculateMobility(
                        board, opponent
                );

        if (currentTurn == player &&
                playerMobility == 0) {

            return -WIN_SCORE;
        }

        if (currentTurn == opponent &&
                opponentMobility == 0) {

            return WIN_SCORE;
        }

        TerritoryResult territory =
                territoryAnalyzer.analyze(board);

        int territoryAdvantage =
                territory.getAdvantage(player);

        int mobilityAdvantage =
                playerMobility - opponentMobility;

        int playerTrapped =
                mobilityAnalyzer.countTrappedAmazons(
                        board, player
                );

        int opponentTrapped =
                mobilityAnalyzer.countTrappedAmazons(
                        board, opponent
                );

        int trappingAdvantage =
                opponentTrapped - playerTrapped;

        return territoryAdvantage * TERRITORY_WEIGHT
                + mobilityAdvantage * MOBILITY_WEIGHT
                + trappingAdvantage * TRAPPING_WEIGHT;
    }
}