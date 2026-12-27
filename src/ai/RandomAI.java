package ai;

import logic.MoveGenerator;

import model.Board;
import model.Move;
import model.Player;

import java.util.List;
import java.util.Random;

public class RandomAI implements AIStrategy {

    private final Random random =
            new Random();

    private final MoveGenerator moveGenerator =
            new MoveGenerator();

    @Override
    public Move chooseMove(
            Board board, Player player) {

        List<Move> moves =
                moveGenerator.generateMoves(
                        board, player
                );

        if (moves.isEmpty()) {

            return null;
        }

        int index = random.nextInt(
                moves.size()
        );

        return moves.get(index);
    }

    @Override
    public String getName() {

        return "Random AI";
    }
}