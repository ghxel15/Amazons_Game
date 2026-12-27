import ai.AIStrategy;

import logic.MoveGenerator;

import model.Board;
import model.Move;
import model.Player;

import java.util.List;

public class FirstLegalAI implements AIStrategy {

    private final MoveGenerator generator =
            new MoveGenerator();

    @Override
    public Move chooseMove(Board board, Player player) {

        List<Move> moves =
                generator.generateMoves(board, player);

        if (moves.isEmpty()) {
            return null;
        }

        return moves.get(0);
    }

    @Override
    public String getName() {

        return "First Legal AI";
    }
}