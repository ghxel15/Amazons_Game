package model;

public class Position {

    private final int row;
    private final int col;

    public Position(int row, int col) {

        if (row < 0 || row >= 10 ||
                col < 0 || col >= 10) {

            throw new IllegalArgumentException(
                    "Invalid position"
            );
        }

        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }
    @Override
    public String toString() {
        return "(" + row + ", " + col + ")";
    }
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Position)) {
            return false;
        }

        Position other = (Position) obj;

        return row == other.row &&
                col == other.col;
    }
    @Override
    public int hashCode() {
        return 31 * row + col;
    }
}