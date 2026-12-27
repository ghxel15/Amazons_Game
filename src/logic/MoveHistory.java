package logic;

import model.GameSnapshot;
import model.Move;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class MoveHistory {

    private final Deque<HistoryEntry> undoStack =
            new ArrayDeque<>();

    private final Deque<HistoryEntry> redoStack =
            new ArrayDeque<>();

    private final List<Move> moves =
            new ArrayList<>();

    public void recordMove(Move move,
                           GameSnapshot before,
                           GameSnapshot after) {

        HistoryEntry entry = new HistoryEntry(
                move, before, after
        );

        undoStack.push(entry);

        moves.add(move);

        redoStack.clear();
    }

    public GameSnapshot undo() {

        if (!canUndo()) {
            return null;
        }

        HistoryEntry entry = undoStack.pop();

        redoStack.push(entry);

        moves.remove(moves.size() - 1);

        return entry.before;
    }

    public GameSnapshot redo() {

        if (!canRedo()) {
            return null;
        }

        HistoryEntry entry = redoStack.pop();

        undoStack.push(entry);

        moves.add(entry.move);

        return entry.after;
    }

    public boolean canUndo() {

        return !undoStack.isEmpty();
    }

    public boolean canRedo() {

        return !redoStack.isEmpty();
    }

    public List<Move> getMoves() {

        return Collections.unmodifiableList(
                new ArrayList<>(moves)
        );
    }

    public int getMoveCount() {

        return moves.size();
    }

    public void clear() {

        undoStack.clear();

        redoStack.clear();

        moves.clear();
    }

    private static class HistoryEntry {

        private final Move move;

        private final GameSnapshot before;

        private final GameSnapshot after;

        private HistoryEntry(Move move,
                             GameSnapshot before,
                             GameSnapshot after) {

            this.move = move;
            this.before = before;
            this.after = after;
        }
    }
    public GameSnapshot getBeforeLastMove() {

        if (undoStack.isEmpty()) {

            return null;
        }

        return undoStack.peek().before;
    }
}