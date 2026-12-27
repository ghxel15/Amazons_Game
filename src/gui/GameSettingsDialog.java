package gui;

import model.GameMode;
import model.Difficulty;

import javax.swing.*;
import java.awt.*;

public class GameSettingsDialog extends JDialog {

    private final JComboBox<GameMode> modeBox;

    private final JComboBox<Difficulty> difficultyBox;

    private boolean confirmed;

    public GameSettingsDialog(JFrame parent) {

        super(parent, "New Game", true);

        setLayout(new BorderLayout(10, 10));

        setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        JPanel settingsPanel = new JPanel(
                new GridLayout(2, 2, 10, 15)
        );

        settingsPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20
                )
        );

        modeBox = new JComboBox<>(
                GameMode.values()
        );

        difficultyBox = new JComboBox<>(
                new Difficulty[]{
                        Difficulty.EASY,
                        Difficulty.MEDIUM,
                        Difficulty.HARD
                }
        );

        difficultyBox.setEnabled(false);

        settingsPanel.add(
                new JLabel("Game Mode:")
        );

        settingsPanel.add(modeBox);

        settingsPanel.add(
                new JLabel("AI Difficulty:")
        );

        settingsPanel.add(difficultyBox);

        modeBox.addActionListener(e -> {

            difficultyBox.setEnabled(
                    modeBox.getSelectedItem()
                            == GameMode.PLAYER_VS_AI
            );
        });

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton startButton =
                new JButton("Start Game");

        JButton cancelButton =
                new JButton("Cancel");

        startButton.addActionListener(e -> {

            confirmed = true;

            dispose();
        });

        cancelButton.addActionListener(e -> {

            confirmed = false;

            dispose();
        });

        buttonPanel.add(cancelButton);

        buttonPanel.add(startButton);

        add(settingsPanel, BorderLayout.CENTER);

        add(buttonPanel, BorderLayout.SOUTH);

        pack();

        setResizable(false);

        setLocationRelativeTo(parent);
    }

    public boolean isConfirmed() {

        return confirmed;
    }

    public GameMode getSelectedMode() {

        return (GameMode)
                modeBox.getSelectedItem();
    }

    public Difficulty getSelectedDifficulty() {

        return (Difficulty)
                difficultyBox.getSelectedItem();
    }
}