package be.kdg.ip3.go.messaging.events;

import java.time.LocalDateTime;

public record MoveMadeEvent(
        String gameId,
        String playerId,
        int row,
        int col,
        String color,
        int capturedStones,
        LocalDateTime timestamp
) {
    public MoveMadeEvent(String gameId, String playerId, int row, int col, String color, int capturedStones) {
        this(gameId, playerId, row, col, color, capturedStones, LocalDateTime.now());
    }
}
