package model;

public class Board {

    public static final int SIZE = 10;

    private final CellType[][] cells;

    public Board(Board other) {

        cells = new CellType[SIZE][SIZE];

        for (int row = 0; row < SIZE; row++) {

            for (int col = 0; col < SIZE; col++) {

                cells[row][col] =
                        other.cells[row][col];
            }
        }
    }
    public Board() {
        cells = new CellType[SIZE][SIZE];
        initializeBoard();
    }

    private void initializeBoard() {

        // Fill the board with empty cells
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                cells[row][col] = CellType.EMPTY;
            }
        }

        // White Amazons
        cells[6][0] = CellType.WHITE_AMAZON;
        cells[6][9] = CellType.WHITE_AMAZON;
        cells[9][3] = CellType.WHITE_AMAZON;
        cells[9][6] = CellType.WHITE_AMAZON;

        // Black Amazons
        cells[0][3] = CellType.BLACK_AMAZON;
        cells[0][6] = CellType.BLACK_AMAZON;
        cells[3][0] = CellType.BLACK_AMAZON;
        cells[3][9] = CellType.BLACK_AMAZON;
    }

    public CellType getCell(Position position) {
        return cells[position.getRow()]
                [position.getCol()];
    }

    public boolean isEmpty(Position position) {
        return getCell(position) == CellType.EMPTY;
    }

    public boolean belongsTo(Position position, Player player) {

        if (position == null || player == null) {
            return false;
        }

        CellType cell = getCell(position);

        if (player == Player.WHITE) {
            return cell == CellType.WHITE_AMAZON;
        }

        return cell == CellType.BLACK_AMAZON;
    }
    public void moveAmazon(Position from, Position to) {

        CellType amazon = getCell(from);

        if (amazon != CellType.WHITE_AMAZON &&
                amazon != CellType.BLACK_AMAZON) {

            throw new IllegalArgumentException(
                    "No Amazon at source position"
            );
        }

        if (!isEmpty(to)) {
            throw new IllegalArgumentException(
                    "Destination is not empty"
            );
        }

        cells[to.getRow()][to.getCol()] = amazon;

        cells[from.getRow()][from.getCol()] =
                CellType.EMPTY;
    }
    public void blockCell(Position position) {

        if (!isEmpty(position)) {

            throw new IllegalArgumentException(
                    "Cell is not empty"
            );
        }

        cells[position.getRow()][position.getCol()] =
                CellType.BLOCKED;
    }
}