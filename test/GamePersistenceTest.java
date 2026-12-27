import logic.Game;

import model.Board;
import model.Position;
import model.Player;
import model.Move;
import model.GameMode;
import model.Difficulty;

import persistence.GameSaveData;
import persistence.SaveManager;
import persistence.SaveLoadException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class GamePersistenceTest {

    public static void main(String[] args)
            throws Exception {

        Game original = new Game();

        original.startNewGame(
                GameMode.PLAYER_VS_AI,
                Difficulty.HARD
        );

        Move whiteMove = new Move(
                new Position(6, 0),
                new Position(6, 4),
                new Position(2, 4),
                Player.WHITE
        );

        Move blackMove = new Move(
                new Position(0, 3),
                new Position(4, 3),
                new Position(5, 3),
                Player.BLACK
        );

        check(
                original.applyMove(whiteMove),
                "White Move"
        );

        check(
                original.applyMove(blackMove),
                "Black Move"
        );

        SaveManager manager = new SaveManager();

        Path path = Files.createTempFile(
                "game-test", ".amazons"
        );

        try {

            manager.save(
                    path,
                    original.createSaveData()
            );

            Game loaded = new Game();

            loaded.loadGame(manager.load(path));

            check(
                    original.getStateSignature()
                            .equals(
                                    loaded.getStateSignature()
                            ),
                    "Game State Restored"
            );

            check(
                    loaded.getCurrentPlayer()
                            == Player.WHITE,
                    "Current Player Restored"
            );

            check(
                    loaded.getGameMode()
                            == GameMode.PLAYER_VS_AI,
                    "Game Mode Restored"
            );

            check(
                    loaded.getDifficulty()
                            == Difficulty.HARD,
                    "Difficulty Restored"
            );

            check(
                    loaded.getMoveCount() == 2,
                    "Move History Restored"
            );

            Board originalBoard =
                    original.getBoard();

            Board loadedBoard =
                    loaded.getBoard();

            for (int row = 0; row < Board.SIZE; row++) {

                for (int col = 0; col < Board.SIZE; col++) {

                    Position position =
                            new Position(row, col);

                    if (originalBoard.getCell(position)
                            != loadedBoard.getCell(position)) {

                        throw new AssertionError(
                                "Board mismatch."
                        );
                    }
                }
            }

            System.out.println(
                    "PASS: Board Restored"
            );

            check(
                    loaded.undo(),
                    "Undo After Loading"
            );

            check(
                    loaded.getMoveCount() == 1,
                    "Undo History"
            );

            check(
                    loaded.redo(),
                    "Redo After Loading"
            );

            check(
                    loaded.getMoveCount() == 2,
                    "Redo History"
            );

            String previousState =
                    loaded.getStateSignature();

            GameSaveData invalidData =
                    new GameSaveData(
                            GameMode.PLAYER_VS_PLAYER,
                            Difficulty.EASY,
                            List.of(blackMove)
                    );

            boolean rejected = false;

            try {

                loaded.loadGame(invalidData);

            } catch (SaveLoadException e) {

                rejected = true;
            }

            check(
                    rejected,
                    "Invalid Game Rejected"
            );

            check(
                    previousState.equals(
                            loaded.getStateSignature()
                    ),
                    "Original State Preserved"
            );

            System.out.println(
                    "\nALL TESTS PASSED"
            );

        } finally {

            Files.deleteIfExists(path);
        }
    }

    private static void check(
            boolean condition,
            String name) {

        if (!condition) {

            throw new AssertionError(
                    "FAIL: " + name
            );
        }

        System.out.println("PASS: " + name);
    }
}