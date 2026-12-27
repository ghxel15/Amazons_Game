package analysis;

import model.Board;
import model.Position;
import model.Player;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

public class TerritoryAnalyzer {

    private static final int INF =
            Integer.MAX_VALUE;

    private static final int[][] DIRECTIONS = {

            {-1, -1},
            {-1,  0},
            {-1,  1},

            { 0, -1},
            { 0,  1},

            { 1, -1},
            { 1,  0},
            { 1,  1}
    };

    public TerritoryResult analyze(Board board) {

        int[][] whiteDistances =
                calculateDistances(
                        board, Player.WHITE
                );

        int[][] blackDistances =
                calculateDistances(
                        board, Player.BLACK
                );

        TerritoryType[][] territories =
                new TerritoryType[Board.SIZE][Board.SIZE];

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position position =
                        new Position(row, col);

                if (!board.isEmpty(position)) {

                    territories[row][col] =
                            TerritoryType.OCCUPIED;

                    continue;
                }

                int white =
                        whiteDistances[row][col];

                int black =
                        blackDistances[row][col];

                if (white == INF && black == INF) {

                    territories[row][col] =
                            TerritoryType.UNREACHABLE;

                } else if (white < black) {

                    territories[row][col] =
                            TerritoryType.WHITE;

                } else if (black < white) {

                    territories[row][col] =
                            TerritoryType.BLACK;

                } else {

                    territories[row][col] =
                            TerritoryType.CONTESTED;
                }
            }
        }

        return new TerritoryResult(territories);
    }

    public int[][] calculateDistances(
            Board board, Player player) {

        int[][] distances =
                new int[Board.SIZE][Board.SIZE];

        for (int[] row : distances) {

            Arrays.fill(row, INF);
        }

        Queue<Position> queue =
                new ArrayDeque<>();

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position position =
                        new Position(row, col);

                if (board.belongsTo(position, player)) {

                    distances[row][col] = 0;

                    queue.offer(position);
                }
            }
        }

        while (!queue.isEmpty()) {

            Position current = queue.poll();

            int currentDistance =
                    distances[current.getRow()]
                            [current.getCol()];

            for (int[] direction : DIRECTIONS) {

                int row = current.getRow()
                        + direction[0];

                int col = current.getCol()
                        + direction[1];

                while (isInsideBoard(row, col)) {

                    Position next =
                            new Position(row, col);

                    if (!board.isEmpty(next)) {

                        break;
                    }

                    if (distances[row][col]
                            > currentDistance + 1) {

                        distances[row][col] =
                                currentDistance + 1;

                        queue.offer(next);
                    }

                    row += direction[0];
                    col += direction[1];
                }
            }
        }

        return distances;
    }

    private boolean isInsideBoard(int row, int col) {

        return row >= 0
                && row < Board.SIZE
                && col >= 0
                && col < Board.SIZE;
    }
}