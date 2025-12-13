package be.kdg.ip3.go.infrastructure;

import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.shared.GoDateTime;
import be.kdg.ip3.go.shared.ProfileId;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "go_games")
public class JpaGoGameEntity {

    @Id
    @Column(name = "game_id", nullable = false)
    private String id;

    @Column(name = "board_data", columnDefinition = "TEXT", nullable = false)
    private String boardData;

    @Column(name = "board_size", nullable = false)
    private int boardSize;

    @Column(name = "current_player", nullable = false)
    @Enumerated(EnumType.STRING)
    private StoneColor currentPlayer;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private GameStatus status;

    @Column(name = "komi", nullable = false)
    private double komi;

    @Column(name = "time_control_minutes", nullable = false)
    private int timeControlMinutes;

    @Column(name = "black_player_id", nullable = false)
    private String blackPlayerId;

    @Column(name = "white_player_id", nullable = false)
    private String whitePlayerId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_updated_at", nullable = false)
    private LocalDateTime lastUpdatedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(name = "consecutive_passes", nullable = false)
    private int consecutivePasses;

    @Column(name = "last_board_hash", columnDefinition = "TEXT")
    private String lastBoardHash;

    @Column(name = "black_captures", nullable = false)
    private int blackCaptures;

    @Column(name = "white_captures", nullable = false)
    private int whiteCaptures;

    @Column(name = "dead_stones_data", columnDefinition = "TEXT")
    private String deadStonesData;

    @Column(name = "black_player_confirmed", nullable = false)
    private boolean blackPlayerConfirmed;

    @Column(name = "white_player_confirmed", nullable = false)
    private boolean whitePlayerConfirmed;


    protected JpaGoGameEntity() {
    } //for JPA

    public JpaGoGameEntity(String id, Board board, StoneColor currentPlayer, GameStatus status,
                           double komi, int timeControlMinutes,
                           String blackPlayerId, String whitePlayerId,
                           LocalDateTime createdAt, LocalDateTime lastUpdatedAt,
                           LocalDateTime endedAt, int consecutivePasses,
                           String lastBoardHash, int blackCaptures, int whiteCaptures,
                           DeadStones deadStones,
                           boolean blackPlayerConfirmed, boolean whitePlayerConfirmed) {
        this.id = id;
        this.boardData = boardToJson(board);
        this.boardSize = board.getSize();
        this.currentPlayer = currentPlayer;
        this.status = status;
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
        this.deadStonesData = deadStonesToJson(deadStones);
        this.blackPlayerConfirmed = blackPlayerConfirmed;
        this.whitePlayerConfirmed = whitePlayerConfirmed;
    }

    public static JpaGoGameEntity fromDomain(GoGame game) {
        return new JpaGoGameEntity(
                game.getGameId().id(),
                game.getBoard(),
                game.getCurrentPlayer(),
                game.getStatus(),
                game.getKomi(),
                game.getTimeControlMinutes(),
                game.getBlackPlayerId().id(),
                game.getWhitePlayerId().id(),
                game.getCreatedAt().dateTime(),
                game.getLastUpdatedAt().dateTime(),
                game.getEndedAt() != null ? game.getEndedAt().dateTime() : null,
                game.getConsecutivePasses(),
                game.getLastBoardHash(),
                game.getBlackCaptures(),
                game.getWhiteCaptures(),
                game.getDeadStones(),
                game.isBlackPlayerConfirmedDeadStones(),
                game.isWhitePlayerConfirmedDeadStones()
        );
    }

    private static DeadStones deadStonesFromJson(String json) {
        if (json == null || json.trim().isEmpty() || json.equals("[]")) {
            return new DeadStones();
        }

        DeadStones deadStones = new DeadStones();
        String trimmed = json.trim();
        if (trimmed.startsWith("[")) {
            trimmed = trimmed.substring(1);
        }
        if (trimmed.endsWith("]")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }

        if (trimmed.trim().isEmpty()) {
            return deadStones;
        }

        String[] positions = trimmed.split("\\},\\s*\\{");
        for (String posStr : positions) {
            String cleaned = posStr.replace("{", "").replace("}", "");
            String[] parts = cleaned.split(",");
            int row = -1, col = -1;
            for (String part : parts) {
                part = part.trim();
                if (part.contains("\"row\"")) {
                    row = Integer.parseInt(part.split(":")[1].trim());
                } else if (part.contains("\"col\"")) {
                    col = Integer.parseInt(part.split(":")[1].trim());
                }
            }
            if (row >= 0 && col >= 0) {
                deadStones.markAsDead(Position.of(row, col));
            }
        }
        return deadStones;
    }

    private static String boardToJson(Board board) {
        String[][] grid = board.toStringArray();
        StringBuilder json = new StringBuilder("[");
        for (int row = 0; row < grid.length; row++) {
            if (row > 0) json.append(",");
            json.append("[");
            for (int col = 0; col < grid[row].length; col++) {
                if (col > 0) json.append(",");
                json.append("\"").append(grid[row][col]).append("\"");
            }
            json.append("]");
        }
        json.append("]");
        return json.toString();
    }

    private static Board boardFromJson(String json, int size) {
        String[][] grid = new String[size][size];
        String cleaned = json.replace("[", "").replace("]", "").replace("\"", "");
        String[] values = cleaned.split(",");
        int index = 0;
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                grid[row][col] = values[index++].trim();
            }
        }
        return Board.fromStringArray(grid);
    }

    private static String deadStonesToJson(DeadStones deadStones) {
        if (deadStones == null || deadStones.count() == 0) {
            return "[]";
        }
        StringBuilder json = new StringBuilder("[");
        boolean first = true;
        for (Position pos : deadStones.getDeadPositions()) {
            if (!first) json.append(",");
            json.append("{\"row\":").append(pos.row()).append(",\"col\":").append(pos.col()).append("}");
            first = false;
        }
        json.append("]");
        return json.toString();
    }

    public GoGame toDomain() {
        Board board = boardFromJson(boardData, boardSize);
        DeadStones deadStones = deadStonesFromJson(deadStonesData);
        return GoGame.reconstruct(
                GameId.of(id),
                board,
                currentPlayer,
                status,
                boardSize,
                komi,
                timeControlMinutes,
                ProfileId.of(blackPlayerId),
                ProfileId.of(whitePlayerId),
                GoDateTime.of(createdAt),
                GoDateTime.of(lastUpdatedAt),
                endedAt != null ? GoDateTime.of(endedAt) : null,
                consecutivePasses,
                lastBoardHash,
                blackCaptures,
                whiteCaptures,
                deadStones,
                blackPlayerConfirmed,
                whitePlayerConfirmed
        );
    }
}
