package gui;

import logic.Game;
import logic.MoveAmazonPhase;
import model.Move;
import model.Board;
import model.Position;
import rendering.AnimationManager;
import model.CellType;
import rendering.IsometricRenderer;
import rendering.IsometricUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;

import logic.ShootArrowPhase;

import java.util.List;
import java.util.Collections;

import analysis.TerritoryResult;
public class BoardPanel extends JPanel {

    private Runnable gameUpdateListener = () -> {};
    private final AnimationManager animations;
    private boolean showLegalMoves = true;
    private final Timer animationTimer;
    private final Game game;
    private final StatusPanel statusPanel;
    private boolean showTerritory = false;

    private TerritoryResult territoryResult;
    private final IsometricRenderer renderer;

    private Position hoveredPosition;
    private Move pendingAIArrow;

    public BoardPanel(Game game,
                      StatusPanel statusPanel) {

        this.game = game;
        this.statusPanel = statusPanel;

        animations = new AnimationManager();

        renderer = new IsometricRenderer(animations);

        hoveredPosition = null;

        setPreferredSize(new Dimension(800, 500));

        setBackground(new Color(35, 39, 46));

        BoardMouseHandler mouseHandler =
                new BoardMouseHandler();

        addMouseListener(mouseHandler);

        addMouseMotionListener(mouseHandler);

        animationTimer = new Timer(
                16, e -> updateAnimation()
        );

        animationTimer.setCoalesce(true);
    }
    public void setShowTerritory(boolean show) {

        showTerritory = show;

        repaint();
    }

    public boolean isShowTerritory() {

        return showTerritory;
    }

    public void setTerritoryResult(
            TerritoryResult result) {

        territoryResult = result;

        repaint();
    }
    public void setGameUpdateListener(Runnable listener) {

        gameUpdateListener =
                Objects.requireNonNull(listener);
    }
    private void updateAnimation() {

        animations.update();

        if (!animations.isRunning()) {

            if (pendingAIArrow != null) {

                Move move = pendingAIArrow;

                pendingAIArrow = null;

                animations.startArrow(
                        move.getTo(),
                        move.getArrow()
                );

                repaint();

                return;
            }

            animationTimer.stop();

            if (!game.isGameOver() &&
                    !game.isAITurn() &&
                    game.getGameMode()
                            == model.GameMode.PLAYER_VS_AI) {

                statusPanel.setMessage(
                        "Your turn."
                );
            }

            gameUpdateListener.run();

            if (game.isGameOver()) {

                JOptionPane.showMessageDialog(
                        this,
                        game.getWinner() + " wins!",
                        "Game Over",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }

        repaint();
    }
    public void stopAnimations() {

        pendingAIArrow = null;

        animations.stop();

        animationTimer.stop();

        repaint();
    }

    public boolean isAnimating() {

        return animationTimer.isRunning();
    }

    private int getOffsetX() {

        return getWidth() / 2;
    }

    private int getOffsetY() {

        int boardHeight = Board.SIZE *
                IsometricUtils.TILE_HEIGHT;

        return (getHeight() - boardHeight) / 2;
    }
    public boolean playAIMove(Move move) {

        if (move == null ||
                !game.isAITurn() ||
                isAnimating()) {

            return false;
        }

        CellType piece = game.getBoard()
                .getCell(move.getFrom());

        if (!game.applyMove(move)) {

            return false;
        }

        pendingAIArrow = move;

        animations.startMovement(
                move.getFrom(),
                move.getTo(),
                piece
        );

        animationTimer.start();

        statusPanel.setMessage(
                "AI is playing..."
        );

        repaint();

        return true;
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        List<Position> validTargets =
                Collections.emptyList();

        if (showLegalMoves &&
                !animationTimer.isRunning() &&
                !game.isGameOver() &&
                !game.isAITurn()) {

            validTargets = game.getValidTargets();
        }

        boolean arrowPhase =
                game.getCurrentPhase()
                        instanceof ShootArrowPhase;

        Board displayBoard = game.getBoard();

        if (pendingAIArrow != null) {

            displayBoard =
                    game.getBoardBeforeLastMove();

            displayBoard.moveAmazon(
                    pendingAIArrow.getFrom(),
                    pendingAIArrow.getTo()
            );
        }

        TerritoryResult visibleTerritory = null;

        if (showTerritory &&
                !animationTimer.isRunning()) {

            visibleTerritory = territoryResult;
        }

        renderer.render(
                g2,
                displayBoard,
                game.getSelectedPosition(),
                hoveredPosition,
                validTargets,
                arrowPhase,
                visibleTerritory,
                getOffsetX(),
                getOffsetY()
        );

        drawCoordinates(g2);

        drawLegend(g2);

        g2.dispose();
    }
    public void setShowLegalMoves(boolean show) {

        showLegalMoves = show;

        repaint();
    }

    public boolean isShowLegalMoves() {

        return showLegalMoves;
    }
    private void drawLegend(Graphics2D g2) {

        int x = 15;
        int y = 25;

        g2.setFont(new Font(
                "Arial", Font.PLAIN, 12));

        drawLegendItem(
                g2, x, y,
                new Color(220, 175, 55),
                "Selected Amazon"
        );

        drawLegendItem(
                g2, x, y + 22,
                new Color(101, 182, 122),
                "Legal Movement"
        );

        drawLegendItem(
                g2, x, y + 44,
                new Color(232, 155, 66),
                "Legal Arrow Target"
        );

        drawLegendItem(
                g2, x, y + 66,
                new Color(110, 165, 205),
                "Hovered Tile"
        );
    }

    private void drawLegendItem(Graphics2D g2,
                                int x,
                                int y,
                                Color color,
                                String text) {

        g2.setColor(color);

        g2.fillRoundRect(
                x, y - 11,
                14, 14, 4, 4
        );

        g2.setColor(Color.LIGHT_GRAY);

        g2.drawString(
                text,
                x + 22,
                y
        );
    }

    private void drawCoordinates(Graphics2D g2) {

        g2.setColor(Color.LIGHT_GRAY);

        g2.setFont(new Font(
                "Arial", Font.PLAIN, 14));

        String text = "Position: ";

        if (hoveredPosition != null) {

            text += hoveredPosition.toString();

        } else {

            text += "-";
        }

        g2.drawString(
                text,
                15,
                getHeight() - 15
        );
    }

    private Position getMousePositionOnBoard(
            MouseEvent e) {

        return IsometricUtils.toBoardPosition(
                e.getX(),
                e.getY(),
                getOffsetX(),
                getOffsetY()
        );
    }

    private void handleClick(Position position) {

        if (game.isGameOver() ||
                game.isAITurn() ||
                position == null ||
                animationTimer.isRunning()) {

            return;
        }

        if (game.getCurrentPhase()
                instanceof MoveAmazonPhase) {

            if (game.selectAmazon(position)) {

                statusPanel.setMessage(
                        "Amazon selected."
                );

            } else {

                Position from =
                        game.getSelectedPosition();

                if (from == null) {

                    statusPanel.setMessage(
                            "Select an Amazon first."
                    );

                    return;
                }

                CellType piece =
                        game.getBoard().getCell(from);

                if (game.moveAmazon(position)) {

                    animations.startMovement(
                            from,
                            position,
                            piece
                    );

                    animationTimer.start();

                    statusPanel.setMessage(
                            "Select an arrow target."
                    );

                } else {

                    statusPanel.setMessage(
                            "Invalid movement."
                    );
                }
            }

        } else {

            Position from =
                    game.getSelectedPosition();

            if (game.shootArrow(position)) {

                animations.startArrow(
                        from, position
                );

                animationTimer.start();

                statusPanel.setMessage(
                        "Turn completed."
                );

            } else {

                statusPanel.setMessage(
                        "Invalid arrow target."
                );
            }
        }

        statusPanel.updateStatus(game);

        gameUpdateListener.run();

        repaint();
    }

    private class BoardMouseHandler
            extends MouseAdapter {

        @Override
        public void mousePressed(MouseEvent e) {

            if (!SwingUtilities.isLeftMouseButton(e)) {
                return;
            }

            Position position =
                    getMousePositionOnBoard(e);

            if (position != null) {

                handleClick(position);
            }
        }

        @Override
        public void mouseMoved(MouseEvent e) {

            Position newPosition =
                    getMousePositionOnBoard(e);

            if (!Objects.equals(
                    hoveredPosition, newPosition)) {

                hoveredPosition = newPosition;

                if (hoveredPosition != null) {

                    setCursor(Cursor.getPredefinedCursor(
                            Cursor.HAND_CURSOR
                    ));

                } else {

                    setCursor(Cursor.getDefaultCursor());
                }

                repaint();
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {

            hoveredPosition = null;

            setCursor(Cursor.getDefaultCursor());

            repaint();
        }
    }
}