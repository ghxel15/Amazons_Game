package ai;

import logic.MoveGenerator;
import logic.MoveExecutor;

import model.Board;
import model.Move;
import model.Player;

import java.util.List;
import java.util.Collections;
import java.util.Random;

public class HeuristicAI implements AIStrategy {

    private static final int MAX_CANDIDATES = 300;

    private final MoveGenerator moveGenerator =
            new MoveGenerator();

    private final MoveExecutor moveExecutor =
            new MoveExecutor();

    private final BoardEvaluator evaluator =
            new BoardEvaluator();

    private final Random random =
            new Random();

    @Override
    public Move chooseMove(Board board, Player player) {

        List<Move> moves =
                moveGenerator.generateMoves(
                        board, player
                );

        if (moves.isEmpty()) {
            return null;
        }

        Collections.shuffle(moves, random);

        Move bestMove = null;

        int bestScore = Integer.MIN_VALUE;

        int limit = Math.min(
                MAX_CANDIDATES,
                moves.size()
        );

        for (int i = 0; i < limit; i++) {

            if (Thread.currentThread().isInterrupted()) {
                return null;
            }

            Move move = moves.get(i);

            Board simulatedBoard =
                    moveExecutor.execute(board, move);

            int score = evaluator.evaluate(
                    simulatedBoard, player
            );

            if (score > bestScore) {

                bestScore = score;

                bestMove = move;
            }

            if (score >= BoardEvaluator.WIN_SCORE) {

                return bestMove;
            }
        }

        return bestMove;
    }

    @Override
    public String getName() {

        return "Heuristic AI";
    }
}