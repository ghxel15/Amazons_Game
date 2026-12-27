package persistence;

import logic.MoveExecutor;

import model.Board;
import model.Difficulty;
import model.GameMode;
import model.Move;
import model.Player;
import model.Position;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class SaveManager {

    private static final String HEADER = "AMAZONS_SAVE_V1";

    private static final int MAX_MOVES = 92;

    public void save(Path path, GameSaveData data)
            throws SaveLoadException {

        Path target = path.toAbsolutePath();

        Path temporaryFile = null;

        try {

            validate(data);

            List<String> lines = new ArrayList<>();

            lines.add(HEADER);

            lines.add(data.getGameMode().name());

            lines.add(data.getDifficulty().name());

            lines.add(String.valueOf(
                    data.getMoves().size()
            ));

            for (Move move : data.getMoves()) {

                lines.add(encodeMove(move));
            }

            temporaryFile = Files.createTempFile(
                    target.getParent(),
                    "amazons-",
                    ".tmp"
            );

            Files.write(
                    temporaryFile,
                    lines,
                    StandardCharsets.UTF_8
            );

            Files.move(
                    temporaryFile,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );

        } catch (IOException | RuntimeException e) {

            throw new SaveLoadException(
                    "Game could not be saved.", e
            );

        } finally {

            if (temporaryFile != null) {

                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException ignored) {
                }
            }
        }
    }

    public GameSaveData load(Path path)
            throws SaveLoadException {

        try {

            if (Files.size(path) > 65536) {

                throw new SaveLoadException(
                        "Save file is too large."
                );
            }

            List<String> lines = Files.readAllLines(
                    path,
                    StandardCharsets.UTF_8
            );

            if (lines.size() < 4) {

                throw new SaveLoadException(
                        "Incomplete save file."
                );
            }

            if (!HEADER.equals(lines.get(0))) {

                throw new SaveLoadException(
                        "Unsupported save format."
                );
            }

            GameMode mode = GameMode.valueOf(
                    lines.get(1)
            );

            Difficulty difficulty = Difficulty.valueOf(
                    lines.get(2)
            );

            int moveCount = Integer.parseInt(
                    lines.get(3)
            );

            if (moveCount < 0 ||
                    moveCount > MAX_MOVES ||
                    lines.size() != moveCount + 4) {

                throw new SaveLoadException(
                        "Invalid move count."
                );
            }

            List<Move> moves = new ArrayList<>();

            for (int i = 0; i < moveCount; i++) {

                moves.add(
                        decodeMove(lines.get(i + 4))
                );
            }

            GameSaveData data = new GameSaveData(
                    mode, difficulty, moves
            );

            validate(data);

            return data;

        } catch (NoSuchFileException e) {

            throw new SaveLoadException(
                    "Save file not found.", e
            );

        } catch (IOException | RuntimeException e) {

            throw new SaveLoadException(
                    "Invalid or unreadable save file.", e
            );
        }
    }

    private String encodeMove(Move move) {

        return move.getPlayer().name() + ","
                + move.getFrom().getRow() + ","
                + move.getFrom().getCol() + ","
                + move.getTo().getRow() + ","
                + move.getTo().getCol() + ","
                + move.getArrow().getRow() + ","
                + move.getArrow().getCol();
    }

    private Move decodeMove(String line) {

        String[] parts = line.split(",", -1);

        if (parts.length != 7) {

            throw new IllegalArgumentException(
                    "Invalid move format."
            );
        }

        Player player = Player.valueOf(parts[0]);

        Position from = new Position(
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2])
        );

        Position to = new Position(
                Integer.parseInt(parts[3]),
                Integer.parseInt(parts[4])
        );

        Position arrow = new Position(
                Integer.parseInt(parts[5]),
                Integer.parseInt(parts[6])
        );

        return new Move(from, to, arrow, player);
    }

    private void validate(GameSaveData data)
            throws SaveLoadException {

        Board board = new Board();

        MoveExecutor executor = new MoveExecutor();

        Player expectedPlayer = Player.WHITE;

        if (data.getMoves().size() > MAX_MOVES) {

            throw new SaveLoadException(
                    "Too many moves."
            );
        }

        for (Move move : data.getMoves()) {

            if (move.getPlayer() != expectedPlayer) {

                throw new SaveLoadException(
                        "Invalid player order."
                );
            }

            try {

                board = executor.execute(board, move);

            } catch (IllegalArgumentException e) {

                throw new SaveLoadException(
                        "Illegal move in save file.", e
                );
            }

            expectedPlayer =
                    expectedPlayer.getOpponent();
        }
    }
}