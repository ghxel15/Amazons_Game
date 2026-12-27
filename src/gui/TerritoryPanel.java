package gui;

import analysis.TerritoryResult;

import javax.swing.*;
import java.awt.*;

public class TerritoryPanel extends JPanel {

    private final JLabel whiteLabel;
    private final JLabel blackLabel;
    private final JLabel contestedLabel;
    private final JLabel unreachableLabel;
    private final JLabel advantageLabel;

    private final TerritoryBar territoryBar;

    public TerritoryPanel() {

        setLayout(new GridLayout(0, 1, 5, 8));

        setBackground(new Color(28, 31, 37));

        setBorder(BorderFactory.createEmptyBorder(
                15, 10, 15, 10
        ));

        JLabel titleLabel =
                new JLabel("Territory Analysis");

        titleLabel.setForeground(Color.WHITE);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        whiteLabel = createLabel(
                new Color(121, 169, 217)
        );

        blackLabel = createLabel(
                new Color(196, 117, 117)
        );

        contestedLabel = createLabel(
                Color.LIGHT_GRAY
        );

        unreachableLabel = createLabel(
                new Color(155, 155, 165)
        );

        advantageLabel = createLabel(
                Color.ORANGE
        );

        territoryBar = new TerritoryBar();

        add(titleLabel);
        add(whiteLabel);
        add(blackLabel);
        add(contestedLabel);
        add(unreachableLabel);
        add(territoryBar);
        add(advantageLabel);
    }

    private JLabel createLabel(Color color) {

        JLabel label = new JLabel();

        label.setForeground(color);

        label.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        return label;
    }

    public void updateAnalysis(
            TerritoryResult result) {

        whiteLabel.setText(
                "White Territory: " +
                        result.getWhiteTerritory()
        );

        blackLabel.setText(
                "Black Territory: " +
                        result.getBlackTerritory()
        );

        contestedLabel.setText(
                "Contested: " +
                        result.getContestedTerritory()
        );

        unreachableLabel.setText(
                "Unreachable: " +
                        result.getUnreachableTerritory()
        );

        int advantage =
                result.getWhiteTerritory()
                        - result.getBlackTerritory();

        if (advantage > 0) {

            advantageLabel.setText(
                    "White Advantage: +" + advantage
            );

        } else if (advantage < 0) {

            advantageLabel.setText(
                    "Black Advantage: +" +
                            Math.abs(advantage)
            );

        } else {

            advantageLabel.setText(
                    "Balanced Territory"
            );
        }

        territoryBar.setResult(result);
    }

    private class TerritoryBar extends JPanel {

        private TerritoryResult result;

        public TerritoryBar() {

            setOpaque(false);

            setPreferredSize(
                    new Dimension(240, 22)
            );
        }

        public void setResult(
                TerritoryResult result) {

            this.result = result;

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (result == null) {
                return;
            }

            int total = result.getTotalEmptyCells();

            if (total == 0) {
                return;
            }

            int width = getWidth();
            int height = getHeight();

            int[] counts = {

                    result.getWhiteTerritory(),

                    result.getBlackTerritory(),

                    result.getContestedTerritory(),

                    result.getUnreachableTerritory()
            };

            Color[] colors = {

                    new Color(121, 169, 217),

                    new Color(196, 117, 117),

                    new Color(177, 173, 165),

                    new Color(85, 91, 101)
            };

            int previousX = 0;
            int cumulative = 0;

            for (int i = 0; i < counts.length; i++) {

                cumulative += counts[i];

                int nextX =
                        width * cumulative / total;

                g.setColor(colors[i]);

                g.fillRect(
                        previousX,
                        0,
                        nextX - previousX,
                        height
                );

                previousX = nextX;
            }
        }
    }
}