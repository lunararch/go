package be.kdg.ip3.go.domain;

import be.kdg.ip3.go.shared.GoDateTime;
import be.kdg.ip3.go.shared.ProfileId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

@Getter
@AggregateRoot
public class GoGame {
    private final GameId gameId;
    private Board board;
    private StoneColor currentPlayer;
    private GameStatus status;
    private final int boardSize;
    private final double komi;
    private final int timeControlMinutes;
    private final ProfileId blackPlayerId;
    private final ProfileId whitePlayerId;
    private final GoDateTime createdAt;
    private GoDateTime lastUpdatedAt;
    private GoDateTime endedAt;
    private int consecutivePasses;
    private String lastBoardHash;
    private int blackCaptures;
    private int whiteCaptures;
    private final DeadStones deadStones;
    private boolean blackPlayerConfirmedDeadStones;
    private boolean whitePlayerConfirmedDeadStones;

    public GoGame(GameId gameId, ProfileId blackPlayerId, ProfileId whitePlayerId, int boardSize, double komi, int timeControlMinutes) {
        this.gameId = gameId != null ? gameId : GameId.generate();
        this.blackPlayerId = blackPlayerId;
        this.whitePlayerId = whitePlayerId;
        this.boardSize = boardSize;
        this.board = new Board(boardSize);
        this.currentPlayer = StoneColor.BLACK;
        this.status = GameStatus.IN_PROGRESS;
        this.komi = komi;
        this.timeControlMinutes = timeControlMinutes;
        this.createdAt = GoDateTime.now();
        this.lastUpdatedAt = GoDateTime.now();
        this.consecutivePasses = 0;
        this.lastBoardHash = board.getBoardHash();
        this.blackCaptures = 0;
        this.whiteCaptures = 0;
        this.deadStones = new DeadStones();
        this.blackPlayerConfirmedDeadStones = false;
        this.whitePlayerConfirmedDeadStones = false;
    }

    private GoGame(GameId gameId, Board board, StoneColor currentPlayer, GameStatus status,
                   int boardSize, double komi, int timeControlMinutes, ProfileId blackPlayerId, ProfileId whitePlayerId,
                   GoDateTime createdAt, GoDateTime lastUpdatedAt, GoDateTime endedAt,
                   int consecutivePasses, String lastBoardHash, int blackCaptures, int whiteCaptures,
                   DeadStones deadStones, boolean blackPlayerConfirmedDeadStones, boolean whitePlayerConfirmedDeadStones) {
        this.gameId = gameId;
        this.board = board;
        this.currentPlayer = currentPlayer;
        this.status = status;
        this.boardSize = boardSize;
        this.komi = komi;
        this.timeControlMinutes = timeControlMinutes;
        this.blackPlayerId = blackPlayerId;
        this.whitePlayerId = whitePlayerId;
        this.createdAt = createdAt;
        this.lastUpdatedAt = lastUpdatedAt;
        this.endedAt = endedAt;
        this.consecutivePasses = consecutivePasses;
        this.lastBoardHash = lastBoardHash;
        this.blackCaptures = blackCaptures;
        this.whiteCaptures = whiteCaptures;
        this.deadStones = deadStones != null ? deadStones : new DeadStones();
        this.blackPlayerConfirmedDeadStones = blackPlayerConfirmedDeadStones;
        this.whitePlayerConfirmedDeadStones = whitePlayerConfirmedDeadStones;
    }

    public static GoGame reconstruct(GameId gameId, Board board, StoneColor currentPlayer,
                                     GameStatus status, int boardSize, double komi, int timeControlMinutes,
                                     ProfileId blackPlayerId, ProfileId whitePlayerId,
                                     GoDateTime createdAt, GoDateTime lastUpdatedAt,
                                     GoDateTime endedAt, int consecutivePasses,
                                     String lastBoardHash, int blackCaptures, int whiteCaptures,
                                     DeadStones deadStones, boolean blackPlayerConfirmedDeadStones,
                                     boolean whitePlayerConfirmedDeadStones) {
        return new GoGame(gameId, board, currentPlayer, status, boardSize, komi, timeControlMinutes,
                blackPlayerId, whitePlayerId, createdAt, lastUpdatedAt, endedAt,
                consecutivePasses, lastBoardHash, blackCaptures, whiteCaptures,
                deadStones, blackPlayerConfirmedDeadStones, whitePlayerConfirmedDeadStones);
    }

    public void makeMove(Position position, ProfileId playerId) {
        validateGameInProgress();
        validatePlayerTurn(playerId);
        executeMoveInternal(position);
    }

    public void makeMoveInternal(Position position) {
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
            this.lastUpdatedAt = GoDateTime.now();

            switchPlayer();

        } catch (IllegalStateException | IllegalArgumentException e) {
            this.board = oldBoard;
            throw e;
        }
    }

    public void pass(ProfileId playerId) {
        validateGameInProgress();
        validatePlayerTurn(playerId);
        executePassInternal();
    }

    public void passInternal() {
        validateGameInProgress();
        executePassInternal();
    }

    private void executePassInternal() {
        this.consecutivePasses++;
        this.lastUpdatedAt = GoDateTime.now();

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
        this.endedAt = GoDateTime.now();
    }

    public void resumeGame(ProfileId playerId) {
        if (status != GameStatus.SCORING) {
            throw new IllegalStateException("Can only resume game from SCORING phase");
        }
        if (!isPlayerInGame(playerId)) {
            throw new IllegalStateException("Only players in the game can resume it");
        }
        this.status = GameStatus.IN_PROGRESS;
        this.consecutivePasses = 0;
        this.endedAt = null;
        this.lastUpdatedAt = GoDateTime.now();
    }

    public void finalizeGame(GameStatus result) {
        if (status != GameStatus.SCORING) {
            throw new IllegalStateException("Can only finalize game from SCORING phase");
        }
        if (result != GameStatus.BLACK_WON && result != GameStatus.WHITE_WON && result != GameStatus.DRAW) {
            throw new IllegalArgumentException("Invalid game result: " + result);
        }
        this.status = result;
        this.lastUpdatedAt = GoDateTime.now();
    }

    public void resign(ProfileId playerId) {
        if (status.isFinished()) {
            throw new IllegalStateException("Game is already finished");
        }
        if (!isPlayerInGame(playerId)) {
            throw new IllegalStateException("Player is not part of this game");
        }
        
        this.status = GameStatus.RESIGNED;
        this.endedAt = GoDateTime.now();
        this.lastUpdatedAt = GoDateTime.now();
    }

    public void toggleDeadStone(Position position, ProfileId playerId) {
        if (status != GameStatus.SCORING) {
            throw new IllegalStateException("Can only mark dead stones during SCORING phase");
        }
        if (!isPlayerInGame(playerId)) {
            throw new IllegalStateException("Player is not part of this game");
        }
        
        StoneColor stoneAtPosition = board.getStoneAt(position);
        if (stoneAtPosition == StoneColor.EMPTY) {
            throw new IllegalArgumentException("No stone at position (" + position.row() + "," + position.col() + ")");
        }
        
        Group group = board.getGroup(position);

        boolean isCurrentlyDead = deadStones.isDead(position);
        
        for (Position stonePos : group.getStones()) {
            if (isCurrentlyDead) {
                deadStones.markAsAlive(stonePos);
            } else {
                deadStones.markAsDead(stonePos);
            }
        }
        
        this.blackPlayerConfirmedDeadStones = false;
        this.whitePlayerConfirmedDeadStones = false;
        this.lastUpdatedAt = GoDateTime.now();
    }

    public void confirmDeadStones(ProfileId playerId) {
        if (status != GameStatus.SCORING) {
            throw new IllegalStateException("Can only confirm dead stones during SCORING phase");
        }
        if (!isPlayerInGame(playerId)) {
            throw new IllegalStateException("Player is not part of this game");
        }
        
        if (blackPlayerId.equals(playerId)) {
            this.blackPlayerConfirmedDeadStones = true;
        } else if (whitePlayerId.equals(playerId)) {
            this.whitePlayerConfirmedDeadStones = true;
        }

        this.lastUpdatedAt = GoDateTime.now();
    }

    public boolean areBothPlayersReady() {
        return blackPlayerConfirmedDeadStones && whitePlayerConfirmedDeadStones;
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

    private void validatePlayerTurn(ProfileId playerId) {
        ProfileId expectedPlayerId = currentPlayer == StoneColor.BLACK ? blackPlayerId : whitePlayerId;
        if (!expectedPlayerId.equals(playerId)) {
            throw new IllegalStateException("Not your turn");
        }
    }

    public boolean isPlayerInGame(ProfileId playerId) {
        return blackPlayerId.equals(playerId) || whitePlayerId.equals(playerId);
    }

    public StoneColor getPlayerColor(ProfileId playerId) {
        if (blackPlayerId.equals(playerId)) {
            return StoneColor.BLACK;
        } else if (whitePlayerId.equals(playerId)) {
            return StoneColor.WHITE;
        }
        return null;
    }

}
