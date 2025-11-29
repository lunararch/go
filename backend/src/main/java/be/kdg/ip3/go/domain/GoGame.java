package be.kdg.ip3.go.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;

@AggregateRoot
public class GoGame {
    private final GameId gameId;
    private Board board;
    private StoneColor currentPlayer;
    private GameStatus status;
    private final int boardSize;
    private final double komi;
    private final String blackPlayerId;
    private final String whitePlayerId;
    private final LocalDateTime createdAt;
    private LocalDateTime lastUpdatedAt;
    private LocalDateTime endedAt;
    private int consecutivePasses;
    private String lastBoardHash;
    private int blackCaptures;
    private int whiteCaptures;

    public GoGame(String blackPlayerId, String whitePlayerId) {
        this(blackPlayerId, whitePlayerId, Board.STANDARD_SIZE, 7.5);
    }

    public GoGame(String blackPlayerId, String whitePlayerId, int boardSize, double komi) {
        this.gameId = GameId.generate();
        this.blackPlayerId = blackPlayerId;
        this.whitePlayerId = whitePlayerId;
        this.boardSize = boardSize;
        this.board = new Board(boardSize);
        this.currentPlayer = StoneColor.BLACK;
        this.status = GameStatus.IN_PROGRESS;
        this.komi = komi;
        this.createdAt = LocalDateTime.now();
        this.lastUpdatedAt = LocalDateTime.now();
        this.consecutivePasses = 0;
        this.lastBoardHash = board.getBoardHash();
        this.blackCaptures = 0;
        this.whiteCaptures = 0;
    }

    private GoGame(GameId gameId, Board board, StoneColor currentPlayer, GameStatus status,
                   int boardSize, double komi, String blackPlayerId, String whitePlayerId,
                   LocalDateTime createdAt, LocalDateTime lastUpdatedAt, LocalDateTime endedAt,
                   int consecutivePasses, String lastBoardHash, int blackCaptures, int whiteCaptures) {
        this.gameId = gameId;
        this.board = board;
        this.currentPlayer = currentPlayer;
        this.status = status;
        this.boardSize = boardSize;
        this.komi = komi;
        this.blackPlayerId = blackPlayerId;
        this.whitePlayerId = whitePlayerId;
        this.createdAt = createdAt;
        this.lastUpdatedAt = lastUpdatedAt;
        this.endedAt = endedAt;
        this.consecutivePasses = consecutivePasses;
        this.lastBoardHash = lastBoardHash;
        this.blackCaptures = blackCaptures;
        this.whiteCaptures = whiteCaptures;
    }

    public static GoGame reconstruct(GameId gameId, Board board, StoneColor currentPlayer,
                                     GameStatus status, int boardSize, double komi,
                                     String blackPlayerId, String whitePlayerId,
                                     LocalDateTime createdAt, LocalDateTime lastUpdatedAt,
                                     LocalDateTime endedAt, int consecutivePasses,
                                     String lastBoardHash, int blackCaptures, int whiteCaptures) {
        return new GoGame(gameId, board, currentPlayer, status, boardSize, komi,
                blackPlayerId, whitePlayerId, createdAt, lastUpdatedAt, endedAt,
                consecutivePasses, lastBoardHash, blackCaptures, whiteCaptures);
    }

    public void makeMove(Position position, String playerId) {
        validateGameInProgress();
        validatePlayerTurn(playerId);
        executeMoveInternal(position);
    }

    public void makeMoveInternal(Position position, String playerId) {
        validateGameInProgress();
        executeMoveInternal(position);
    }

    private void executeMoveInternal(Position position) {
        Board oldBoard = board;

        try {
            this.board = board.withMove(position, currentPlayer);

            if (board.getBoardHash().equals(lastBoardHash)) {
                this.board = oldBoard;
                throw new IllegalStateException("Ko rule violation - cannot recreate previous board state");
            }

            int capturedStones = countCapturedStones(oldBoard, board);
            if (currentPlayer == StoneColor.BLACK) {
                this.blackCaptures += capturedStones;
            } else {
                this.whiteCaptures += capturedStones;
            }

            this.consecutivePasses = 0;
            this.lastBoardHash = oldBoard.getBoardHash();
            this.lastUpdatedAt = LocalDateTime.now();

            switchPlayer();

        } catch (IllegalStateException | IllegalArgumentException e) {
            this.board = oldBoard;
            throw e;
        }
    }

    public void pass(String playerId) {
        validateGameInProgress();
        validatePlayerTurn(playerId);
        executePassInternal();
    }

    public void passInternal(String playerId) {
        validateGameInProgress();
        executePassInternal();
    }

    private void executePassInternal() {
        this.consecutivePasses++;
        this.lastUpdatedAt = LocalDateTime.now();

        if (consecutivePasses >= 2) {
            endGame();
        } else {
            switchPlayer();
        }
    }

    private int countCapturedStones(Board oldBoard, Board newBoard) {
        int oldStones = countStones(oldBoard, currentPlayer.opposite());
        int newStones = countStones(newBoard, currentPlayer.opposite());
        return oldStones - newStones;
    }

    private int countStones(Board board, StoneColor color) {
        int count = 0;
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                if (board.getStoneAt(Position.of(row, col)) == color) {
                    count++;
                }
            }
        }
        return count;
    }

    private void endGame() {
        this.status = GameStatus.SCORING;
        this.endedAt = LocalDateTime.now();
    }

    public void resumeGame(String playerId) {
        if (status != GameStatus.SCORING) {
            throw new IllegalStateException("Can only resume game from SCORING phase");
        }
        if (!isPlayerInGame(playerId)) {
            throw new IllegalStateException("Only players in the game can resume it");
        }
        this.status = GameStatus.IN_PROGRESS;
        this.consecutivePasses = 0;
        this.endedAt = null;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public void finalizeGame(GameStatus result) {
        if (status != GameStatus.SCORING) {
            throw new IllegalStateException("Can only finalize game from SCORING phase");
        }
        if (result != GameStatus.BLACK_WON && result != GameStatus.WHITE_WON && result != GameStatus.DRAW) {
            throw new IllegalArgumentException("Invalid game result: " + result);
        }
        this.status = result;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    private void switchPlayer() {
        this.currentPlayer = currentPlayer.opposite();
    }

    private void validateGameInProgress() {
        if (!status.isPlayable()) {
            if (status.isInScoringPhase()) {
                throw new IllegalStateException("Game is in scoring phase. Resume the game to continue playing.");
            }
            throw new IllegalStateException("Game is already finished");
        }
    }

    private void validatePlayerTurn(String playerId) {
        String expectedPlayerId = currentPlayer == StoneColor.BLACK ? blackPlayerId : whitePlayerId;
        if (!expectedPlayerId.equals(playerId)) {
            throw new IllegalStateException("Not your turn");
        }
    }

    public boolean isPlayerInGame(String playerId) {
        return blackPlayerId.equals(playerId) || whitePlayerId.equals(playerId);
    }

    public StoneColor getPlayerColor(String playerId) {
        if (blackPlayerId.equals(playerId)) {
            return StoneColor.BLACK;
        } else if (whitePlayerId.equals(playerId)) {
            return StoneColor.WHITE;
        }
        return null;
    }

    public GameId getGameId() {
        return gameId;
    }

    public Board getBoard() {
        return board;
    }

    public StoneColor getCurrentPlayer() {
        return currentPlayer;
    }

    public GameStatus getStatus() {
        return status;
    }

    public int getBoardSize() {
        return boardSize;
    }

    public double getKomi() {
        return komi;
    }

    public String getBlackPlayerId() {
        return blackPlayerId;
    }

    public String getWhitePlayerId() {
        return whitePlayerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public int getConsecutivePasses() {
        return consecutivePasses;
    }

    public String getLastBoardHash() {
        return lastBoardHash;
    }

    public int getBlackCaptures() {
        return blackCaptures;
    }

    public int getWhiteCaptures() {
        return whiteCaptures;
    }
}
