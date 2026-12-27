package persistence;

import model.Difficulty;
import model.GameMode;
import model.Move;

import java.util.List;
import java.util.Objects;

public class GameSaveData {

    private final GameMode gameMode;
    private final Difficulty difficulty;
    private final List<Move> moves;

    public GameSaveData(GameMode gameMode,
                        Difficulty difficulty,
                        List<Move> moves) {

        this.gameMode = Objects.requireNonNull(gameMode);

        this.difficulty = Objects.requireNonNull(difficulty);

        this.moves = List.copyOf(moves);
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public List<Move> getMoves() {
        return moves;
    }
}