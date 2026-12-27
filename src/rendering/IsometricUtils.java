package rendering;
import model.Board;
import model.Position;

import java.awt.Point;
import java.awt.Polygon;

public final class IsometricUtils {

    public static final int TILE_WIDTH = 64;
    public static final int TILE_HEIGHT = 32;
    public static final int TILE_DEPTH = 18;

    private IsometricUtils() {
    }

    public static Point toScreen(
            int row, int col,
            int offsetX, int offsetY) {

        int x = (col - row) * TILE_WIDTH / 2
                + offsetX;

        int y = (col + row) * TILE_HEIGHT / 2
                + offsetY;

        return new Point(x, y);
    }

    public static Point toScreen(
            Position position,
            int offsetX, int offsetY) {

        return toScreen(
                position.getRow(),
                position.getCol(),
                offsetX,
                offsetY
        );
    }

    public static Polygon createTile(int x, int y) {

        int halfWidth = TILE_WIDTH / 2;
        int halfHeight = TILE_HEIGHT / 2;

        return new Polygon(
                new int[]{
                        x,
                        x + halfWidth,
                        x,
                        x - halfWidth
                },
                new int[]{
                        y,
                        y + halfHeight,
                        y + TILE_HEIGHT,
                        y + halfHeight
                },
                4
        );
    }
    public static Position toBoardPosition(
            int mouseX, int mouseY,
            int offsetX, int offsetY) {

        double x = mouseX - offsetX;
        double y = mouseY - offsetY;

        double col = (
                x / (TILE_WIDTH / 2.0) +
                        y / (TILE_HEIGHT / 2.0)
        ) / 2.0;

        double row = (
                y / (TILE_HEIGHT / 2.0) -
                        x / (TILE_WIDTH / 2.0)
        ) / 2.0;

        int boardRow = (int) Math.floor(row);
        int boardCol = (int) Math.floor(col);

        if (boardRow < 0 || boardRow >= Board.SIZE ||
                boardCol < 0 || boardCol >= Board.SIZE) {

            return null;
        }

        return new Position(boardRow, boardCol);
    }
}