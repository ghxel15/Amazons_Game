package gui;

import logic.Game;

import analysis.TerritoryAnalyzer;
import analysis.TerritoryResult;

import ai.AIController;

import model.GameMode;

import persistence.GameSaveData;
import persistence.SaveManager;
import persistence.SaveLoadException;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.nio.file.Path;
import java.nio.file.Files;

public class GameFrame extends JFrame {

    private final TerritoryAnalyzer territoryAnalyzer =
            new TerritoryAnalyzer();

    private final AIController aiController =
            new AIController();

    private final SaveManager saveManager =
            new SaveManager();

    private final Game game;

    private final BoardPanel boardPanel;
    private final StatusPanel statusPanel;
    private final HistoryPanel historyPanel;
    private final TerritoryPanel territoryPanel;

    private JButton undoButton;
    private JButton redoButton;
    private JButton cancelButton;
    private JButton saveButton;
    private JButton loadButton;

    private Path currentSavePath;

    private String savedState;

    public GameFrame() {

        game = new Game();

        savedState = game.getStateSignature();

        setTitle("Amazons - 2.5D Strategy Game");

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE
        );

        setLayout(new BorderLayout());

        statusPanel = new StatusPanel();

        historyPanel = new HistoryPanel();

        territoryPanel = new TerritoryPanel();

        boardPanel = new BoardPanel(
                game, statusPanel
        );

        JPanel rightPanel =
                new JPanel(new BorderLayout());

        rightPanel.setPreferredSize(
                new Dimension(280, 500)
        );

        rightPanel.add(
                historyPanel,
                BorderLayout.CENTER
        );

        rightPanel.add(
                territoryPanel,
                BorderLayout.SOUTH
        );

        add(statusPanel, BorderLayout.NORTH);

        add(boardPanel, BorderLayout.CENTER);

        add(rightPanel, BorderLayout.EAST);

        add(createControlPanel(), BorderLayout.SOUTH);

        setJMenuBar(createMenuBar());

        boardPanel.setGameUpdateListener(
                this::refreshUI
        );

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                exitGame();
            }
        });

        refreshUI();

        pack();

        setMinimumSize(getSize());

        setLocationRelativeTo(null);

        setVisible(true);
    }

    private JMenuBar createMenuBar() {

        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

        JMenuItem newGameItem =
                new JMenuItem("New Game");

        JMenuItem saveItem =
                new JMenuItem("Save Game");

        JMenuItem saveAsItem =
                new JMenuItem("Save As");

        JMenuItem loadItem =
                new JMenuItem("Load Game");

        JMenuItem exitItem =
                new JMenuItem("Exit");

        newGameItem.addActionListener(
                new NewGameHandler()
        );

        saveItem.addActionListener(
                e -> saveGame(false)
        );

        saveAsItem.addActionListener(
                e -> saveGame(true)
        );

        loadItem.addActionListener(
                e -> loadGame()
        );

        exitItem.addActionListener(
                e -> exitGame()
        );

        fileMenu.add(newGameItem);

        fileMenu.addSeparator();

        fileMenu.add(saveItem);

        fileMenu.add(saveAsItem);

        fileMenu.add(loadItem);

        fileMenu.addSeparator();

        fileMenu.add(exitItem);

        menuBar.add(fileMenu);

        return menuBar;
    }

    private JPanel createControlPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER, 10, 10
                )
        );

        panel.setBackground(
                new Color(35, 39, 46)
        );

        JButton newGameButton =
                new JButton("New Game");

        saveButton = new JButton("Save Game");

        loadButton = new JButton("Load Game");

        undoButton = new JButton("Undo");

        redoButton = new JButton("Redo");

        cancelButton =
                new JButton("Cancel Selection");

        JButton exitButton = new JButton("Exit");

        JCheckBox legalMovesCheckBox =
                new JCheckBox(
                        "Show Legal Moves", true
                );

        legalMovesCheckBox.setForeground(
                Color.WHITE
        );

        legalMovesCheckBox.setBackground(
                new Color(35, 39, 46)
        );

        JCheckBox territoryCheckBox =
                new JCheckBox(
                        "Show Territory", false
                );

        territoryCheckBox.setForeground(
                Color.WHITE
        );

        territoryCheckBox.setBackground(
                new Color(35, 39, 46)
        );

        newGameButton.addActionListener(
                new NewGameHandler()
        );

        saveButton.addActionListener(
                e -> saveGame(false)
        );

        loadButton.addActionListener(
                e -> loadGame()
        );

        undoButton.addActionListener(e -> {

            if (boardPanel.isAnimating()
                    || aiController.isThinking()) {

                return;
            }

            if (game.getGameMode()
                    == GameMode.PLAYER_VS_AI) {

                if (game.undo()) {

                    if (game.isAITurn()
                            && game.canUndo()) {

                        game.undo();
                    }

                    statusPanel.setMessage(
                            "Moves undone."
                    );
                }

            } else {

                if (game.undo()) {

                    statusPanel.setMessage(
                            "Move undone."
                    );
                }
            }

            refreshUI();
        });

        redoButton.addActionListener(e -> {

            if (boardPanel.isAnimating()
                    || aiController.isThinking()) {

                return;
            }

            if (game.redo()) {

                if (game.getGameMode()
                        == GameMode.PLAYER_VS_AI
                        && game.isAITurn()
                        && game.canRedo()) {

                    game.redo();
                }

                statusPanel.setMessage(
                        "Move restored."
                );
            }

            refreshUI();
        });

        cancelButton.addActionListener(e -> {

            if (game.isGameOver()
                    || game.isAITurn()
                    || aiController.isThinking()
                    || boardPanel.isAnimating()) {

                return;
            }

            boardPanel.stopAnimations();

            game.cancelSelection();

            refreshUI();

            statusPanel.setMessage(
                    "Selection cancelled."
            );
        });

        legalMovesCheckBox.addActionListener(
                e -> boardPanel.setShowLegalMoves(
                        legalMovesCheckBox.isSelected()
                )
        );

        territoryCheckBox.addActionListener(
                e -> boardPanel.setShowTerritory(
                        territoryCheckBox.isSelected()
                )
        );

        exitButton.addActionListener(
                e -> exitGame()
        );

        panel.add(newGameButton);
        panel.add(saveButton);
        panel.add(loadButton);
        panel.add(undoButton);
        panel.add(redoButton);
        panel.add(cancelButton);
        panel.add(legalMovesCheckBox);
        panel.add(territoryCheckBox);
        panel.add(exitButton);

        return panel;
    }

    private JFileChooser createFileChooser() {

        JFileChooser chooser = new JFileChooser();

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "Amazons Save Files (*.amazons)",
                        "amazons"
                )
        );

        chooser.setAcceptAllFileFilterUsed(false);

        if (currentSavePath != null) {

            chooser.setSelectedFile(
                    currentSavePath.toFile()
            );
        }

        return chooser;
    }

    private boolean saveGame(boolean saveAs) {

        if (game.hasPendingMove()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Complete the current turn before saving.",
                    "Incomplete Turn",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        if (boardPanel.isAnimating()
                || aiController.isThinking()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please wait until the current action finishes.",
                    "Game Busy",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        Path target = currentSavePath;

        if (target == null || saveAs) {

            JFileChooser chooser =
                    createFileChooser();

            int result =
                    chooser.showSaveDialog(this);

            if (result != JFileChooser.APPROVE_OPTION) {

                return false;
            }

            target = chooser.getSelectedFile()
                    .toPath();

            if (!target.toString()
                    .toLowerCase(java.util.Locale.ROOT)
                    .endsWith(".amazons")) {

                target = Path.of(
                        target.toString() + ".amazons"
                );
            }

            if (Files.exists(target)) {

                int overwrite =
                        JOptionPane.showConfirmDialog(
                                this,
                                "Replace the existing save file?",
                                "Confirm Overwrite",
                                JOptionPane.YES_NO_OPTION
                        );

                if (overwrite != JOptionPane.YES_OPTION) {

                    return false;
                }
            }
        }

        try {

            GameSaveData data =
                    game.createSaveData();

            saveManager.save(target, data);

            currentSavePath =
                    target.toAbsolutePath();

            savedState =
                    game.getStateSignature();

            refreshUI();

            statusPanel.setMessage(
                    "Game saved successfully."
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Game saved successfully.",
                    "Save Game",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return true;

        } catch (SaveLoadException
                 | IllegalStateException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    private void loadGame() {

        if (boardPanel.isAnimating()
                || aiController.isThinking()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please wait until the current action finishes.",
                    "Game Busy",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        JFileChooser chooser =
                createFileChooser();

        int result = chooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {

            return;
        }

        Path path = chooser.getSelectedFile()
                .toPath();

        try {

            GameSaveData data =
                    saveManager.load(path);

            if (!confirmUnsavedChanges()) {

                return;
            }

            aiController.cancel();

            boardPanel.stopAnimations();

            game.loadGame(data);

            currentSavePath =
                    path.toAbsolutePath();

            savedState =
                    game.getStateSignature();

            refreshUI();

            statusPanel.setMessage(
                    "Game loaded successfully."
            );

        } catch (SaveLoadException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Load Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private boolean hasUnsavedChanges() {

        return !game.getStateSignature()
                .equals(savedState);
    }

    private boolean confirmUnsavedChanges() {

        if (!hasUnsavedChanges()) {

            return true;
        }

        String[] options = {
                "Save",
                "Discard",
                "Cancel"
        };

        int result = JOptionPane.showOptionDialog(
                this,
                "Do you want to save your game before continuing?",
                "Unsaved Changes",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[0]
        );

        if (result == 0) {

            return saveGame(false);
        }

        if (result == 1) {

            return true;
        }

        return false;
    }

    private void exitGame() {

        if (!confirmUnsavedChanges()) {

            return;
        }

        int result =
                JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to exit?",
                        "Exit Game",
                        JOptionPane.YES_NO_OPTION
                );

        if (result == JOptionPane.YES_OPTION) {

            aiController.cancel();

            boardPanel.stopAnimations();

            dispose();
        }
    }

    private void updateWindowTitle() {

        String title =
                "Amazons - 2.5D Strategy Game";

        if (currentSavePath != null) {

            title += " - "
                    + currentSavePath.getFileName();
        }

        if (hasUnsavedChanges()) {

            title += " *";
        }

        setTitle(title);
    }

    private void refreshUI() {

        statusPanel.updateStatus(game);

        historyPanel.updateHistory(game);

        boolean busy =
                boardPanel.isAnimating()
                        || aiController.isThinking();

        if (!boardPanel.isAnimating()) {

            TerritoryResult result =
                    territoryAnalyzer.analyze(
                            game.getBoard()
                    );

            territoryPanel.updateAnalysis(result);

            boardPanel.setTerritoryResult(result);
        }

        undoButton.setEnabled(
                game.canUndo() && !busy
        );

        redoButton.setEnabled(
                game.canRedo() && !busy
        );

        cancelButton.setEnabled(
                !busy
                        && !game.isAITurn()
                        && !game.isGameOver()
        );

        saveButton.setEnabled(
                !busy && !game.hasPendingMove()
        );

        loadButton.setEnabled(!busy);

        updateWindowTitle();

        boardPanel.repaint();

        if (!busy && game.isAITurn()) {

            requestAIMove();
        }
    }

    private void requestAIMove() {

        statusPanel.setMessage(
                "AI is thinking..."
        );

        undoButton.setEnabled(false);

        redoButton.setEnabled(false);

        cancelButton.setEnabled(false);

        saveButton.setEnabled(false);

        loadButton.setEnabled(false);

        aiController.requestMove(

                game,

                move -> {

                    if (!boardPanel.playAIMove(move)) {

                        handleAIError(
                                "AI could not make a move."
                        );

                        return;
                    }

                    refreshUI();
                },

                this::handleAIError
        );
    }

    private void handleAIError(String message) {

        statusPanel.setMessage(message);

        undoButton.setEnabled(game.canUndo());

        redoButton.setEnabled(game.canRedo());

        saveButton.setEnabled(
                !game.hasPendingMove()
        );

        loadButton.setEnabled(true);

        updateWindowTitle();

        JOptionPane.showMessageDialog(
                this,
                message,
                "AI Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private class NewGameHandler
            implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {

            if (boardPanel.isAnimating()
                    || aiController.isThinking()) {

                JOptionPane.showMessageDialog(
                        GameFrame.this,
                        "Please wait until the current action finishes."
                );

                return;
            }

            GameSettingsDialog dialog =
                    new GameSettingsDialog(
                            GameFrame.this
                    );

            dialog.setVisible(true);

            if (!dialog.isConfirmed()) {

                return;
            }

            if (!confirmUnsavedChanges()) {

                return;
            }

            aiController.cancel();

            boardPanel.stopAnimations();

            game.startNewGame(
                    dialog.getSelectedMode(),
                    dialog.getSelectedDifficulty()
            );

            currentSavePath = null;

            savedState = game.getStateSignature();

            refreshUI();

            statusPanel.setMessage(
                    "New game started."
            );
        }
    }
}