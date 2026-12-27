package ai;

import model.Difficulty;

public final class AIFactory {

    private AIFactory() {
    }

    public static AIStrategy createAI(
            Difficulty difficulty) {

        switch (difficulty) {

            case EASY:
                return new RandomAI();

            case MEDIUM:
                return new HeuristicAI();

            case HARD:
                return new MinimaxAI();

            default:
                throw new IllegalArgumentException(
                        "Unknown difficulty."
                );
        }
    }
}