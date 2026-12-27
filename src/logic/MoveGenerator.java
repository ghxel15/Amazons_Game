package logic;

import model.Board;
import model.Move;
import model.Player;
import model.Position;

import java.util.ArrayList;
import java.util.List;

public class MoveGenerator {

    private final MovementValidator movementValidator =
            new MovementValidator();

    private final ArrowValidator arrowValidator =
            new ArrowValidator();

    public List<Move> generateMoves(
            Board board, Player player) {

        List<Move> moves = new ArrayList<>();

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position from =
                        new Position(row, col);

                if (!board.belongsTo(from, player)) {
                    continue;
                }

                List<Position> destinations =
                        movementValidator.getValidMoves(
                                board, from
                        );

                for (Position to : destinations) {

                    Board temporaryBoard =
                            new Board(board);

                    temporaryBoard.moveAmazon(
                            from, to
                    );

                    for (int ar = 0;
                         ar < Board.SIZE; ar++) {

                        for (int ac = 0;
                             ac < Board.SIZE; ac++) {

                            Position arrow =
                                    new Position(ar, ac);

                            if (arrowValidator.isValid(
                                    temporaryBoard,
                                    to,
                                    arrow)) {

                                moves.add(new Move(
                                        from,
                                        to,
                                        arrow,
                                        player
                                ));
                            }
                        }
                    }
                }
            }
        }

        return moves;
    }
}