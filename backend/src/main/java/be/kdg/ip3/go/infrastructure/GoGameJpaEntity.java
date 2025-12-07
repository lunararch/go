package be.kdg.ip3.go.infrastructure;

import be.kdg.ip3.go.domain.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "go_games")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GoGameJpaEntity {

    @Id
    @Column(name = "game_id", nullable = false)
    private String gameId;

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

    public static GoGameJpaEntity fromDomain(GoGame game) {
        GoGameJpaEntity entity = new GoGameJpaEntity();
        entity.setGameId(game.getGameId().id());
        entity.setBoardData(boardToJson(game.getBoard()));
        entity.setBoardSize(game.getBoardSize());
        entity.setCurrentPlayer(game.getCurrentPlayer());
        entity.setStatus(game.getStatus());
        entity.setKomi(game.getKomi());
        entity.setTimeControlMinutes(game.getTimeControlMinutes());
        entity.setBlackPlayerId(game.getBlackPlayerId());
        entity.setWhitePlayerId(game.getWhitePlayerId());
        entity.setCreatedAt(game.getCreatedAt());
        entity.setLastUpdatedAt(game.getLastUpdatedAt());
        entity.setEndedAt(game.getEndedAt());
        entity.setConsecutivePasses(game.getConsecutivePasses());
        entity.setLastBoardHash(game.getLastBoardHash());
        entity.setBlackCaptures(game.getBlackCaptures());
        entity.setWhiteCaptures(game.getWhiteCaptures());
        entity.setDeadStonesData(deadStonesToJson(game.getDeadStones()));
        entity.setBlackPlayerConfirmed(game.isBlackPlayerConfirmedDeadStones());
        entity.setWhitePlayerConfirmed(game.isWhitePlayerConfirmedDeadStones());
        return entity;
    }

    public GoGame toDomain() {
        Board board = boardFromJson(boardData, boardSize);
        DeadStones deadStones = deadStonesFromJson(deadStonesData);
        return GoGame.reconstruct(
                GameId.of(gameId),
                board,
                currentPlayer,
                status,
                boardSize,
                komi,
                timeControlMinutes,
                blackPlayerId,
                whitePlayerId,
                createdAt,
                lastUpdatedAt,
                endedAt,
                consecutivePasses,
                lastBoardHash,
                blackCaptures,
                whiteCaptures,
                deadStones,
                blackPlayerConfirmed,
                whitePlayerConfirmed
        );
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
}
