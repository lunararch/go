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

    public static GoGameJpaEntity fromDomain(GoGame game) {
        GoGameJpaEntity entity = new GoGameJpaEntity();
        entity.setGameId(game.getGameId().id());
        entity.setBoardData(boardToJson(game.getBoard()));
        entity.setBoardSize(game.getBoardSize());
        entity.setCurrentPlayer(game.getCurrentPlayer());
        entity.setStatus(game.getStatus());
        entity.setKomi(game.getKomi());
        entity.setBlackPlayerId(game.getBlackPlayerId());
        entity.setWhitePlayerId(game.getWhitePlayerId());
        entity.setCreatedAt(game.getCreatedAt());
        entity.setLastUpdatedAt(game.getLastUpdatedAt());
        entity.setEndedAt(game.getEndedAt());
        entity.setConsecutivePasses(game.getConsecutivePasses());
        entity.setLastBoardHash(game.getLastBoardHash());
        entity.setBlackCaptures(game.getBlackCaptures());
        entity.setWhiteCaptures(game.getWhiteCaptures());
        return entity;
    }

    public GoGame toDomain() {
        Board board = boardFromJson(boardData, boardSize);
        return GoGame.reconstruct(
                GameId.of(gameId),
                board,
                currentPlayer,
                status,
                boardSize,
                komi,
                blackPlayerId,
                whitePlayerId,
                createdAt,
                lastUpdatedAt,
                endedAt,
                consecutivePasses,
                lastBoardHash,
                blackCaptures,
                whiteCaptures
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
}
