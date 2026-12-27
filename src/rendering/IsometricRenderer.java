package rendering;

import model.Board;
import model.CellType;
import model.Position;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
import java.awt.*;
import java.util.List;
import analysis.TerritoryResult;
import analysis.TerritoryType;
public class IsometricRenderer {

    private final Color whiteTerritoryColor =
            new Color(121, 169, 217);

    private final Color blackTerritoryColor =
            new Color(196, 117, 117);

    private final Color contestedTerritoryColor =
            new Color(177, 173, 165);

    private final Color unreachableTerritoryColor =
            new Color(85, 91, 101);
    private final Color validMoveTile =
            new Color(101, 182, 122);

    private final Color validArrowTile =
            new Color(232, 155, 66);

    private final AssetManager assets =
            new AssetManager();

    private final AnimationManager animations;

    private final Color lightTile =
            new Color(222, 207, 177);

    private final Color darkTile =
            new Color(139, 110, 80);

    private final Color selectedTile =
            new Color(220, 175, 55);

    public IsometricRenderer(
            AnimationManager animations) {

        this.animations = animations;
    }
    public void render(Graphics2D g2,
                       Board board,
                       Position selected,
                       Position hovered,
                       List<Position> validTargets,
                       boolean arrowPhase,
                       TerritoryResult territoryResult,
                       int offsetX,
                       int offsetY) {

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        drawBoard(
                g2,
                selected,
                hovered,
                validTargets,
                arrowPhase,
                territoryResult,
                offsetX,
                offsetY
        );

        drawPieces(g2, board, offsetX, offsetY);

        drawAnimation(g2, offsetX, offsetY);
    }

    private final Color hoverTile =
            new Color(110, 165, 205);

    private void drawBoard(Graphics2D g2,
                           Position selected,
                           Position hovered,
                           List<Position> validTargets,
                           boolean arrowPhase,
                           TerritoryResult territoryResult,
                           int offsetX,
                           int offsetY) {

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Point point = IsometricUtils.toScreen(
                        row, col, offsetX, offsetY
                );

                Position position =
                        new Position(row, col);

                Color color = (row + col) % 2 == 0
                        ? lightTile : darkTile;

                if (territoryResult != null) {

                    color = getTerritoryColor(
                            territoryResult.getTerritory(
                                    position
                            ),
                            color
                    );
                }

                boolean valid =
                        validTargets.contains(position);

                if (position.equals(selected)) {

                    color = selectedTile;

                } else if (valid) {

                    color = arrowPhase
                            ? validArrowTile
                            : validMoveTile;

                } else if (position.equals(hovered)) {

                    color = hoverTile;
                }

                drawTile(
                        g2,
                        point.x,
                        point.y,
                        color,
                        row,
                        col
                );

                if (valid) {

                    drawTargetIndicator(
                            g2,
                            point.x,
                            point.y,
                            arrowPhase
                    );
                }

                if (position.equals(hovered)) {

                    drawHoverOutline(
                            g2,
                            point.x,
                            point.y
                    );
                }
            }
        }
    }
    private Color getTerritoryColor(
            TerritoryType type,
            Color defaultColor) {

        switch (type) {

            case WHITE:
                return whiteTerritoryColor;

            case BLACK:
                return blackTerritoryColor;

            case CONTESTED:
                return contestedTerritoryColor;

            case UNREACHABLE:
                return unreachableTerritoryColor;

            default:
                return defaultColor;
        }
    }
    private void drawTargetIndicator(Graphics2D g2,
                                     int x,
                                     int y,
                                     boolean arrowPhase) {

        int centerY = y +
                IsometricUtils.TILE_HEIGHT / 2;

        if (arrowPhase) {

            g2.setColor(new Color(130, 65, 15, 180));

            g2.setStroke(new BasicStroke(2));

            g2.drawOval(
                    x - 8,
                    centerY - 5,
                    16,
                    10
            );

            g2.drawLine(
                    x - 5, centerY,
                    x + 5, centerY
            );

            g2.drawLine(
                    x, centerY - 4,
                    x, centerY + 4
            );

        } else {

            g2.setColor(new Color(25, 100, 45, 150));

            g2.fillOval(
                    x - 6,
                    centerY - 4,
                    12,
                    8
            );
        }

        g2.setStroke(new BasicStroke(1));
    }
    private void drawHoverOutline(Graphics2D g2,
                                  int x, int y) {

        Polygon tile =
                IsometricUtils.createTile(x, y);

        g2.setColor(new Color(255, 255, 255, 200));

        g2.setStroke(new BasicStroke(2));

        g2.drawPolygon(tile);

        g2.setStroke(new BasicStroke(1));
    }

    private void drawTile(Graphics2D g2,
                          int x, int y,
                          Color color,
                          int row, int col) {

        int hw = IsometricUtils.TILE_WIDTH / 2;
        int hh = IsometricUtils.TILE_HEIGHT / 2;
        int h = IsometricUtils.TILE_HEIGHT;
        int d = IsometricUtils.TILE_DEPTH;

        // Left side

        if (row == Board.SIZE - 1) {

            Polygon leftSide = new Polygon(
                    new int[]{x - hw, x, x, x - hw},
                    new int[]{
                            y + hh,
                            y + h,
                            y + h + d,
                            y + hh + d
                    },
                    4
            );

            g2.setColor(color.darker());
            g2.fillPolygon(leftSide);
        }

        // Right side

        if (col == Board.SIZE - 1) {

            Polygon rightSide = new Polygon(
                    new int[]{x, x + hw, x + hw, x},
                    new int[]{
                            y + h,
                            y + hh,
                            y + hh + d,
                            y + h + d
                    },
                    4
            );

            g2.setColor(color.darker().darker());
            g2.fillPolygon(rightSide);
        }

        // Top surface

        Polygon tile =
                IsometricUtils.createTile(x, y);

        String textureName = (row + col) % 2 == 0
                ? "light_tile" : "dark_tile";

        BufferedImage texture =
                assets.getImage(textureName);

        if (texture != null) {

            Shape oldClip = g2.getClip();

            g2.clip(tile);

            Rectangle bounds = tile.getBounds();

            g2.drawImage(
                    texture,
                    bounds.x,
                    bounds.y,
                    bounds.width,
                    bounds.height,
                    null
            );

            g2.setClip(oldClip);

            if (color.equals(selectedTile) ||
                    color.equals(hoverTile) ||
                    color.equals(validMoveTile) ||
                    color.equals(validArrowTile) ||
                    color.equals(whiteTerritoryColor) ||
                    color.equals(blackTerritoryColor) ||
                    color.equals(contestedTerritoryColor) ||
                    color.equals(unreachableTerritoryColor)) {

                g2.setColor(new Color(
                        color.getRed(),
                        color.getGreen(),
                        color.getBlue(),
                        150
                ));

                g2.fillPolygon(tile);
            }

        } else {

            g2.setColor(color);
            g2.fillPolygon(tile);
        }

        g2.setColor(new Color(0, 0, 0, 45));
        g2.setStroke(new BasicStroke(1));
        g2.drawPolygon(tile);
    }

    private void drawPieces(Graphics2D g2,
                            Board board,
                            int offsetX,
                            int offsetY) {

        for (int depth = 0;
             depth <= (Board.SIZE - 1) * 2;
             depth++) {

            for (int row = 0;
                 row < Board.SIZE;
                 row++) {

                int col = depth - row;

                if (col < 0 || col >= Board.SIZE) {
                    continue;
                }

                Position position =
                        new Position(row, col);

                if (animations.isRunning() &&
                        position.equals(animations.getTo())) {

                    continue;
                }

                CellType cell =
                        board.getCell(position);

                Point point =
                        IsometricUtils.toScreen(
                                position,
                                offsetX,
                                offsetY
                        );

                int x = point.x;

                int y = point.y +
                        IsometricUtils.TILE_HEIGHT / 2;

                switch (cell) {

                    case WHITE_AMAZON:

                        drawAmazon(g2, x, y,
                                Color.WHITE);
                        break;

                    case BLACK_AMAZON:

                        drawAmazon(g2, x, y,
                                new Color(45, 48, 55));
                        break;

                    case BLOCKED:

                        drawBlocked(g2, x, y);
                        break;

                    case EMPTY:
                        break;
                }
            }
        }
    }

    private void drawAmazon(Graphics2D g2, int x, int y, Color color) {

        String spriteName = color.equals(Color.WHITE)
                ? "white_amazon"
                : "black_amazon";

        BufferedImage sprite =
                assets.getImage(spriteName);

        if (sprite != null) {

            g2.setColor(new Color(0, 0, 0, 65));

            g2.fillOval(
                    x - 15, y - 4,
                    36, 17
            );

            g2.drawImage(
                    sprite,
                    x - 28,
                    y - 65,
                    56,
                    70,
                    null
            );

            return;
        }
        // Shadow


        g2.setColor(new Color(0, 0, 0, 65));

        g2.fillOval(
                x - 15, y - 4,
                36, 17
        );

        // Base

        g2.setColor(color.darker());

        g2.fillRoundRect(
                x - 16, y - 12,
                32, 17, 8, 8
        );

        g2.setColor(color);

        g2.fillOval(
                x - 16, y - 17,
                32, 15
        );

        // Body

        Polygon body = new Polygon(
                new int[]{
                        x - 11,
                        x - 6,
                        x - 8,
                        x + 8,
                        x + 6,
                        x + 11
                },
                new int[]{
                        y - 12,
                        y - 28,
                        y - 40,
                        y - 40,
                        y - 28,
                        y - 12
                },
                6
        );

        g2.setColor(color);
        g2.fillPolygon(body);

        g2.setColor(color.darker());
        g2.drawPolygon(body);

        // Crown

        Polygon crown = new Polygon(
                new int[]{
                        x - 11,
                        x - 12,
                        x - 5,
                        x,
                        x + 5,
                        x + 12,
                        x + 11
                },
                new int[]{
                        y - 37,
                        y - 49,
                        y - 43,
                        y - 53,
                        y - 43,
                        y - 49,
                        y - 37
                },
                7
        );

        g2.setColor(color);
        g2.fillPolygon(crown);

        g2.setColor(color.darker());
        g2.drawPolygon(crown);

        // Crown decoration

        g2.setColor(new Color(210, 165, 50));

        g2.fillOval(
                x - 3, y - 43,
                6, 6
        );
    }

    private void drawBlocked(Graphics2D g2,
                             int x, int y) {

        BufferedImage sprite =
                assets.getImage("blocked");

        if (sprite != null) {

            g2.drawImage(
                    sprite,
                    x - 23,
                    y - 35,
                    46,
                    42,
                    null
            );

            return;
        }
        g2.setColor(new Color(0, 0, 0, 80));

        g2.fillOval(
                x - 17, y - 5,
                34, 16
        );

        Polygon rock = new Polygon(
                new int[]{
                        x - 16,
                        x - 10,
                        x + 7,
                        x + 16,
                        x + 11,
                        x - 8
                },
                new int[]{
                        y - 3,
                        y - 19,
                        y - 23,
                        y - 8,
                        y + 4,
                        y + 5
                },
                6
        );

        g2.setColor(new Color(75, 78, 85));
        g2.fillPolygon(rock);

        g2.setColor(new Color(45, 48, 52));
        g2.drawPolygon(rock);

        g2.setColor(new Color(185, 65, 55));
        g2.setStroke(new BasicStroke(3));

        g2.drawLine(
                x - 6, y - 15,
                x + 6, y - 5
        );

        g2.drawLine(
                x + 6, y - 15,
                x - 6, y - 5
        );

        g2.setStroke(new BasicStroke(1));
    }

    private void drawAnimation(Graphics2D g2,
                               int offsetX,
                               int offsetY) {

        if (!animations.isRunning()) {
            return;
        }

        Point start = IsometricUtils.toScreen(
                animations.getFrom(),
                offsetX,
                offsetY
        );

        Point end = IsometricUtils.toScreen(
                animations.getTo(),
                offsetX,
                offsetY
        );

        double progress =
                animations.getSmoothProgress();

        int x = (int) (
                start.x +
                        (end.x - start.x) * progress
        );

        int y = (int) (
                start.y +
                        (end.y - start.y) * progress
        );

        y += IsometricUtils.TILE_HEIGHT / 2;

        if (animations.getType() ==
                AnimationManager.AnimationType.MOVEMENT) {

            Color color =
                    animations.getMovingPiece()
                            == CellType.WHITE_AMAZON

                            ? Color.WHITE
                            : new Color(45, 48, 55);

            drawAmazon(g2, x, y, color);

        } else if (animations.getType() ==
                AnimationManager.AnimationType.ARROW) {

            double angle = Math.atan2(
                    end.y - start.y,
                    end.x - start.x
            );

            int height = (int) (
                    Math.sin(progress * Math.PI) * 45
            );

            drawArrow(g2, x, y - height, angle);
        }
    }
    private void drawArrow(Graphics2D g2,
                           int x, int y,
                           double angle) {

        AffineTransform oldTransform =
                g2.getTransform();

        g2.translate(x, y);
        g2.rotate(angle);

        BufferedImage sprite =
                assets.getImage("arrow");

        if (sprite != null) {

            g2.drawImage(
                    sprite,
                    -25, -6,
                    50, 12,
                    null
            );

        } else {

            g2.setStroke(new BasicStroke(3));

            g2.setColor(new Color(155, 105, 55));

            g2.drawLine(-22, 0, 12, 0);

            g2.setColor(Color.LIGHT_GRAY);

            Polygon arrowHead = new Polygon(
                    new int[]{12, 22, 12},
                    new int[]{-5, 0, 5},
                    3
            );

            g2.fillPolygon(arrowHead);

            g2.setColor(Color.WHITE);

            g2.drawLine(-22, 0, -28, -5);
            g2.drawLine(-22, 0, -28, 5);

            g2.setStroke(new BasicStroke(1));
        }

        g2.setTransform(oldTransform);
    }
}