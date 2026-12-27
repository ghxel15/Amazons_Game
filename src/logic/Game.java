package logic;
import model.GameMode;
import model.Difficulty;
import java.util.Objects;
import model.Board;
import model.Move;
import model.Player;
import model.Position;

import java.util.Collections;
import java.util.List;
import model.GameSnapshot;

import persistence.GameSaveData;
import persistence.SaveLoadException;
public class Game {

    private GameMode gameMode =
            GameMode.PLAYER_VS_PLAYER;

    private Difficulty difficulty =
            Difficulty.EASY;

    private final Player humanPlayer =
            Player.WHITE;

    private final Player aiPlayer =
            Player.BLACK;
    private MoveHistory moveHistory =
            new MoveHistory();
    private Board board;
    private Board temporaryBoard;

    private Player currentPlayer;
    private Player winner;

    private TurnPhase currentPhase;

    private Position selectedPosition;
    private Position pendingFrom;
    private Position pendingTo;

    private boolean gameOver;

    private final MoveExecutor moveExecutor;
    private final MovementValidator movementValidator;

    public Game() {

        moveExecutor = new MoveExecutor();
        movementValidator = new MovementValidator();

        resetGame();
    }

    public void resetGame() {

        board = new Board();

        temporaryBoard = null;

        currentPlayer = Player.WHITE;

        currentPhase = new MoveAmazonPhase();

        selectedPosition = null;

        pendingFrom = null;

        pendingTo = null;

        gameOver = false;

        winner = null;

        moveHistory.clear();
    }

    public Board getBoard() {

        if (temporaryBoard != null) {
            return new Board(temporaryBoard);
        }

        return new Board(board);
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public TurnPhase getCurrentPhase() {
        return currentPhase;
    }

    public Position getSelectedPosition() {
        return selectedPosition;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public Player getWinner() {
        return winner;
    }

    public boolean selectAmazon(Position position) {

        if (gameOver || position == null) {
            return false;
        }

        if (!(currentPhase instanceof MoveAmazonPhase)) {
            return false;
        }

        if (!board.belongsTo(position, currentPlayer)) {
            return false;
        }

        selectedPosition = position;

        return true;
    }

    public boolean moveAmazon(Position destination) {

        if (gameOver || destination == null ||
                selectedPosition == null) {
            return false;
        }

        if (!(currentPhase instanceof MoveAmazonPhase)) {
            return false;
        }

        if (!currentPhase.isValid(
                board, selectedPosition, destination)) {
            return false;
        }

        temporaryBoard = new Board(board);

        temporaryBoard.moveAmazon(
                selectedPosition, destination
        );

        pendingFrom = selectedPosition;
        pendingTo = destination;

        selectedPosition = destination;

        currentPhase = currentPhase.nextPhase();

        return true;
    }

    public boolean shootArrow(Position target) {

        if (gameOver || target == null) {
            return false;
        }

        if (!(currentPhase instanceof ShootArrowPhase)) {
            return false;
        }

        if (temporaryBoard == null || pendingTo == null) {
            return false;
        }

        if (!currentPhase.isValid(
                temporaryBoard, pendingTo, target)) {

            return false;
        }

        GameSnapshot before = createSnapshot();

        Move move = new Move(
                pendingFrom,
                pendingTo,
                target,
                currentPlayer
        );

        board = moveExecutor.execute(board, move);

        temporaryBoard = null;

        selectedPosition = null;

        pendingFrom = null;

        pendingTo = null;

        currentPhase = currentPhase.nextPhase();

        switchPlayer();

        checkGameOver();

        GameSnapshot after = createSnapshot();

        moveHistory.recordMove(
                move, before, after
        );

        return true;
    }
    private GameSnapshot createSnapshot() {

        return new GameSnapshot(
                board,
                currentPlayer,
                winner,
                gameOver
        );
    }

    private void restoreSnapshot(GameSnapshot snapshot) {

        board = snapshot.getBoard();

        currentPlayer = snapshot.getCurrentPlayer();

        winner = snapshot.getWinner();

        gameOver = snapshot.isGameOver();

        temporaryBoard = null;

        selectedPosition = null;

        pendingFrom = null;

        pendingTo = null;

        currentPhase = new MoveAmazonPhase();
    }

    public boolean undo() {

        if (!canUndo()) {
            return false;
        }

        GameSnapshot snapshot = moveHistory.undo();

        restoreSnapshot(snapshot);

        return true;
    }

    public boolean redo() {

        if (!canRedo()) {
            return false;
        }

        GameSnapshot snapshot = moveHistory.redo();

        restoreSnapshot(snapshot);

        return true;
    }

    public boolean canUndo() {

        return temporaryBoard == null
                && moveHistory.canUndo();
    }

    public boolean canRedo() {

        return temporaryBoard == null
                && moveHistory.canRedo();
    }

    public List<Move> getMoveHistory() {

        return moveHistory.getMoves();
    }

    public int getMoveCount() {

        return moveHistory.getMoveCount();
    }
    private void switchPlayer() {

        currentPlayer = currentPlayer.getOpponent();
    }

    public List<Position> getValidTargets() {

        if (gameOver || selectedPosition == null) {
            return Collections.emptyList();
        }

        Board activeBoard = temporaryBoard != null
                ? temporaryBoard : board;

        return currentPhase.getValidTargets(
                activeBoard, selectedPosition
        );
    }

    public boolean hasLegalMoves(Player player) {

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                Position position = new Position(row, col);

                if (board.belongsTo(position, player)) {

                    if (!movementValidator
                            .getValidMoves(board, position)
                            .isEmpty()) {

                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void checkGameOver() {

        if (!hasLegalMoves(currentPlayer)) {

            gameOver = true;

            winner = currentPlayer.getOpponent();
        }
    }

    public void cancelSelection() {

        if (gameOver) {
            return;
        }

        temporaryBoard = null;

        selectedPosition = null;
        pendingFrom = null;
        pendingTo = null;

        currentPhase = new MoveAmazonPhase();
    }
    public GameMode getGameMode() {

        return gameMode;
    }

    public Difficulty getDifficulty() {

        return difficulty;
    }

    public Player getHumanPlayer() {

        return humanPlayer;
    }

    public Player getAIPlayer() {

        return aiPlayer;
    }

    public boolean isAITurn() {

        return !gameOver
                && gameMode == GameMode.PLAYER_VS_AI
                && currentPlayer == aiPlayer;
    }

    public void startNewGame(
            GameMode mode,
            Difficulty difficulty) {

        this.gameMode =
                Objects.requireNonNull(mode);

        this.difficulty =
                Objects.requireNonNull(difficulty);

        resetGame();
    }
    public boolean applyMove(Move move) {

        if (gameOver ||
                move == null ||
                temporaryBoard != null) {

            return false;
        }

        if (!(currentPhase instanceof MoveAmazonPhase)) {

            return false;
        }

        if (move.getPlayer() != currentPlayer) {

            return false;
        }

        Board nextBoard;

        try {

            nextBoard = moveExecutor.execute(
                    board, move
            );

        } catch (IllegalArgumentException e) {

            return false;
        }

        GameSnapshot before = createSnapshot();

        board = nextBoard;

        temporaryBoard = null;

        selectedPosition = null;

        pendingFrom = null;

        pendingTo = null;

        currentPhase = new MoveAmazonPhase();

        switchPlayer();

        checkGameOver();

        GameSnapshot after = createSnapshot();

        moveHistory.recordMove(
                move, before, after
        );

        return true;
    }
    public Board getBoardBeforeLastMove() {

        GameSnapshot snapshot =
                moveHistory.getBeforeLastMove();

        if (snapshot == null) {

            return new Board(board);
        }

        return snapshot.getBoard();
    }
    public boolean hasPendingMove() {

        return temporaryBoard != null;
    }

    public GameSaveData createSaveData() {

        if (hasPendingMove()) {

            throw new IllegalStateException(
                    "Complete the current turn before saving."
            );
        }

        return new GameSaveData(
                gameMode,
                difficulty,
                moveHistory.getMoves()
        );
    }

    public void loadGame(GameSaveData data)
            throws SaveLoadException {

        if (data == null) {

            throw new SaveLoadException(
                    "Save data is missing."
            );
        }

        Game loadedGame = new Game();

        loadedGame.startNewGame(
                data.getGameMode(),
                data.getDifficulty()
        );

        for (Move move : data.getMoves()) {

            if (!loadedGame.applyMove(move)) {

                throw new SaveLoadException(
                        "Invalid move in save file."
                );
            }
        }

        this.gameMode = loadedGame.gameMode;

        this.difficulty = loadedGame.difficulty;

        this.moveHistory = loadedGame.moveHistory;

        restoreSnapshot(
                loadedGame.createSnapshot()
        );
    }

    public String getStateSignature() {

        StringBuilder signature = new StringBuilder();

        signature.append(gameMode.name()).append("|");

        signature.append(difficulty.name()).append("|");

        for (Move move : moveHistory.getMoves()) {

            signature.append(move.getPlayer().name())
                    .append(",")

                    .append(move.getFrom().getRow())
                    .append(",")

                    .append(move.getFrom().getCol())
                    .append(",")

                    .append(move.getTo().getRow())
                    .append(",")

                    .append(move.getTo().getCol())
                    .append(",")

                    .append(move.getArrow().getRow())
                    .append(",")

                    .append(move.getArrow().getCol())
                    .append(";");
        }

        if (hasPendingMove()) {

            signature.append("|PENDING|");

            signature.append(pendingFrom);

            signature.append(pendingTo);
        }

        return signature.toString();
    }
}