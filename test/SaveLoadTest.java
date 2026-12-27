import persistence.GameSaveData;
import persistence.SaveManager;
import persistence.SaveLoadException;

import model.GameMode;
import model.Difficulty;
import model.Move;
import model.Player;
import model.Position;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class SaveLoadTest {

    public static void main(String[] args)
            throws Exception {

        SaveManager manager = new SaveManager();

        Move move = new Move(
                new Position(6, 0),
                new Position(6, 4),
                new Position(2, 4),
                Player.WHITE
        );

        GameSaveData data = new GameSaveData(
                GameMode.PLAYER_VS_AI,
                Difficulty.HARD,
                List.of(move)
        );

        Path path = Files.createTempFile(
                "amazons-test", ".amazons"
        );

        try {

            manager.save(path, data);

            System.out.println("PASS: Save Game");

            GameSaveData loaded = manager.load(path);

            check(
                    loaded.getGameMode()
                            == GameMode.PLAYER_VS_AI,
                    "Game Mode"
            );

            check(
                    loaded.getDifficulty()
                            == Difficulty.HARD,
                    "Difficulty"
            );

            check(
                    loaded.getMoves().size() == 1,
                    "Move Count"
            );

            Move loadedMove = loaded.getMoves().get(0);

            check(
                    loadedMove.getFrom().equals(
                            move.getFrom()
                    )
                            && loadedMove.getTo().equals(
                            move.getTo()
                    )
                            && loadedMove.getArrow().equals(
                            move.getArrow()
                    )
                            && loadedMove.getPlayer()
                            == move.getPlayer(),
                    "Move Data"
            );

            Files.writeString(path, "INVALID FILE");

            boolean rejected = false;

            try {

                manager.load(path);

            } catch (SaveLoadException e) {

                rejected = true;
            }

            check(rejected, "Corrupted File");

            Files.delete(path);

            rejected = false;

            try {

                manager.load(path);

            } catch (SaveLoadException e) {

                rejected = true;
            }

            check(rejected, "Missing File");

            System.out.println("ALL TESTS PASSED");

        } finally {

            Files.deleteIfExists(path);
        }
    }

    private static void check(boolean condition,
                              String testName) {

        if (!condition) {

            throw new AssertionError(
                    "FAIL: " + testName
            );
        }

        System.out.println("PASS: " + testName);
    }
}