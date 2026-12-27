package ai;

import logic.Game;

import model.Board;
import model.Move;
import model.Player;

import javax.swing.SwingWorker;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

import java.util.function.Consumer;

public class AIController {

    private SwingWorker<Move, Void> worker;

    public boolean isThinking() {

        return worker != null;
    }

    public void requestMove(
            Game game,
            Consumer<Move> onMove,
            Consumer<String> onError) {

        if (isThinking() || !game.isAITurn()) {

            return;
        }

        Board board = game.getBoard();

        Player player = game.getAIPlayer();

        AIStrategy strategy =
                AIFactory.createAI(
                        game.getDifficulty()
                );

        worker = new SwingWorker<Move, Void>() {

            @Override
            protected Move doInBackground() {

                return strategy.chooseMove(
                        board, player
                );
            }

            @Override
            protected void done() {

                if (worker != this) {

                    return;
                }

                worker = null;

                try {

                    if (isCancelled()) {
                        return;
                    }

                    Move move = get();

                    onMove.accept(move);

                } catch (CancellationException e) {

                    // Cancelled AI request.

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    onError.accept("AI interrupted.");

                } catch (ExecutionException e) {

                    onError.accept(
                            "AI error: " +
                                    e.getCause().getMessage()
                    );
                }
            }
        };

        worker.execute();
    }

    public void cancel() {

        if (worker != null) {

            SwingWorker<Move, Void> oldWorker =
                    worker;

            worker = null;

            oldWorker.cancel(true);
        }
    }
}