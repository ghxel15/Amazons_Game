package model;

public enum Player {

    WHITE,
    BLACK;

    public Player getOpponent() {

        if (this == WHITE) {
            return BLACK;
        }

        return WHITE;
    }
}