package be.kdg.ip3.go.messaging.events;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class MoveMadeEvent extends GameEvent {
    private final String gameId;
    private final String playerId;
    private final int row;
    private final int col;
    private final String color;
    private final int capturedStones;

    public MoveMadeEvent(String gameId, String playerId, int row, int col, String color, int capturedStones, LocalDateTime timestamp) {
        super("MOVE_MADE", timestamp);
        this.gameId = gameId;
        this.playerId = playerId;
        this.row = row;
        this.col = col;
        this.color = color;
        this.capturedStones = capturedStones;
    }

    public MoveMadeEvent(String gameId, String playerId, int row, int col, String color, int capturedStones) {
        this(gameId, playerId, row, col, color, capturedStones, LocalDateTime.now());
    }
}
