package gui;

import logic.Game;

import javax.swing.*;
import java.awt.*;

public class StatusPanel extends JPanel {

    private final JLabel playerLabel;
    private final JLabel phaseLabel;
    private final JLabel messageLabel;

    public StatusPanel() {

        setLayout(new GridLayout(3, 1, 5, 5));

        setBorder(BorderFactory.createEmptyBorder(
                10, 15, 10, 15));

        setBackground(new Color(35, 39, 46));

        playerLabel = new JLabel();
        phaseLabel = new JLabel();
        messageLabel = new JLabel("Welcome to Amazons!");

        playerLabel.setFont(
                new Font("Arial", Font.BOLD, 20));

        phaseLabel.setFont(
                new Font("Arial", Font.PLAIN, 16));

        messageLabel.setFont(
                new Font("Arial", Font.PLAIN, 14));

        playerLabel.setForeground(Color.WHITE);
        phaseLabel.setForeground(Color.LIGHT_GRAY);
        messageLabel.setForeground(Color.ORANGE);

        add(playerLabel);
        add(phaseLabel);
        add(messageLabel);
    }

    public void updateStatus(Game game) {

        if (game.isGameOver()) {

            playerLabel.setText(
                    "Winner: " + game.getWinner()
            );

            phaseLabel.setText("GAME OVER");

        } else if (game.isAITurn()) {

            playerLabel.setText(
                    "Current Player: BLACK (AI)"
            );

            phaseLabel.setText(
                    "AI Difficulty: " +
                            game.getDifficulty()
            );

        } else {

            playerLabel.setText(
                    "Current Player: " +
                            game.getCurrentPlayer()
            );

            phaseLabel.setText(
                    game.getCurrentPhase()
                            .getInstruction()
            );
        }
    }

    public void setMessage(String message) {
        messageLabel.setText(message);
    }
}