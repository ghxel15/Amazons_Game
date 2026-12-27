package model;

import java.util.Objects;

public class GameSnapshot {

    private final Board board;
    private final Player currentPlayer;
    private final Player winner;
    private final boolean gameOver;

    public GameSnapshot(Board board,
                        Player currentPlayer,
                        Player winner,
                        boolean gameOver) {

        this.board = new Board(board);

        this.currentPlayer =
                Objects.requireNonNull(currentPlayer);

        this.winner = winner;
        this.gameOver = gameOver;
    }

    public Board getBoard() {
        return new Board(board);
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Player getWinner() {
        return winner;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}