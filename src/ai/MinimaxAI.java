package ai;

import logic.MoveGenerator;
import logic.MoveExecutor;

import model.Board;
import model.Move;
import model.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class MinimaxAI implements AIStrategy {

    private static final int MAX_DEPTH = 3;

    private static final int ROOT_CANDIDATES = 100;

    private static final int ROOT_LIMIT = 12;

    private static final int CHILD_CANDIDATES = 24;

    private static final int CHILD_LIMIT = 6;

    private static final long TIME_LIMIT_MS = 3000;

    private final MoveGenerator moveGenerator =
            new MoveGenerator();

    private final MoveExecutor moveExecutor =
            new MoveExecutor();

    private final BoardEvaluator evaluator =
            new BoardEvaluator();

    private final Random random = new Random();

    private long deadline;

    @Override
    public Move chooseMove(Board board, Player player) {

        deadline = System.nanoTime()
                + TIME_LIMIT_MS * 1_000_000L;

        List<Move> moves = new ArrayList<>(
                moveGenerator.generateMoves(board, player)
        );

        if (moves.isEmpty()) {
            return null;
        }

        Move bestMove = moves.get(0);

        try {

            List<ScoredMove> candidates =
                    orderMoves(
                            board,
                            moves,
                            player,
                            ROOT_CANDIDATES,
                            ROOT_LIMIT
                    );

            bestMove = candidates.get(0).move;

            for (int depth = 2;
                 depth <= MAX_DEPTH;
                 depth++) {

                int bestScore = Integer.MIN_VALUE;

                int alpha = Integer.MIN_VALUE;

                Move iterationBest = bestMove;

                for (ScoredMove candidate : candidates) {

                    checkTime();

                    Board nextBoard =
                            moveExecutor.execute(
                                    board,
                                    candidate.move
                            );

                    int score = minimax(
                            nextBoard,
                            depth - 1,
                            player.getOpponent(),
                            player,
                            alpha,
                            Integer.MAX_VALUE
                    );

                    if (score > bestScore) {

                        bestScore = score;

                        iterationBest = candidate.move;
                    }

                    alpha = Math.max(alpha, bestScore);
                }

                bestMove = iterationBest;

                if (bestScore >=
                        BoardEvaluator.WIN_SCORE - MAX_DEPTH) {

                    break;
                }
            }

        } catch (SearchTimeoutException e) {

            // Keep the last completed search result.
        }

        if (Thread.currentThread().isInterrupted()) {
            return null;
        }

        return bestMove;
    }

    private int minimax(Board board,
                        int depth,
                        Player currentPlayer,
                        Player aiPlayer,
                        int alpha,
                        int beta) {

        checkTime();

        int score = evaluator.evaluate(
                board,
                aiPlayer,
                currentPlayer
        );

        if (score >= BoardEvaluator.WIN_SCORE) {

            return score + depth;
        }

        if (score <= -BoardEvaluator.WIN_SCORE) {

            return score - depth;
        }

        if (depth == 0) {
            return score;
        }

        List<Move> moves = new ArrayList<>(
                moveGenerator.generateMoves(
                        board, currentPlayer
                )
        );

        if (moves.isEmpty()) {

            return currentPlayer == aiPlayer
                    ? -BoardEvaluator.WIN_SCORE - depth
                    : BoardEvaluator.WIN_SCORE + depth;
        }

        List<ScoredMove> candidates =
                orderMoves(
                        board,
                        moves,
                        currentPlayer,
                        CHILD_CANDIDATES,
                        CHILD_LIMIT
                );

        if (currentPlayer == aiPlayer) {

            int bestScore = Integer.MIN_VALUE;

            for (ScoredMove candidate : candidates) {

                checkTime();

                Board nextBoard =
                        moveExecutor.execute(
                                board, candidate.move
                        );

                int value = minimax(
                        nextBoard,
                        depth - 1,
                        currentPlayer.getOpponent(),
                        aiPlayer,
                        alpha,
                        beta
                );

                bestScore = Math.max(
                        bestScore, value
                );

                alpha = Math.max(alpha, bestScore);

                if (beta <= alpha) {
                    break;
                }
            }

            return bestScore;

        } else {

            int bestScore = Integer.MAX_VALUE;

            for (ScoredMove candidate : candidates) {

                checkTime();

                Board nextBoard =
                        moveExecutor.execute(
                                board, candidate.move
                        );

                int value = minimax(
                        nextBoard,
                        depth - 1,
                        currentPlayer.getOpponent(),
                        aiPlayer,
                        alpha,
                        beta
                );

                bestScore = Math.min(
                        bestScore, value
                );

                beta = Math.min(beta, bestScore);

                if (beta <= alpha) {
                    break;
                }
            }

            return bestScore;
        }
    }

    private List<ScoredMove> orderMoves(
            Board board,
            List<Move> moves,
            Player player,
            int sampleLimit,
            int resultLimit) {

        Collections.shuffle(moves, random);

        List<ScoredMove> scoredMoves =
                new ArrayList<>();

        int limit = Math.min(
                sampleLimit, moves.size()
        );

        for (int i = 0; i < limit; i++) {

            checkTime();

            Move move = moves.get(i);

            Board nextBoard =
                    moveExecutor.execute(board, move);

            int score = evaluator.evaluate(
                    nextBoard,
                    player,
                    player.getOpponent()
            );

            scoredMoves.add(
                    new ScoredMove(move, score)
            );
        }

        scoredMoves.sort(
                Comparator.comparingInt(
                        (ScoredMove m) -> m.score
                ).reversed()
        );

        return new ArrayList<>(
                scoredMoves.subList(
                        0,
                        Math.min(
                                resultLimit,
                                scoredMoves.size()
                        )
                )
        );
    }

    private void checkTime() {

        if (Thread.currentThread().isInterrupted()
                || System.nanoTime() >= deadline) {

            throw new SearchTimeoutException();
        }
    }

    @Override
    public String getName() {

        return "Minimax AI";
    }

    private static class ScoredMove {

        private final Move move;
        private final int score;

        public ScoredMove(Move move, int score) {

            this.move = move;
            this.score = score;
        }
    }

    private static class SearchTimeoutException
            extends RuntimeException {
    }
}