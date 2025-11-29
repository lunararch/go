package be.kdg.ip3.go.messaging.events;

import java.time.LocalDateTime;

public record GameEndedEvent(
        String gameId,
        String winner,
        String status,
        LocalDateTime timestamp
) {
    public GameEndedEvent(String gameId, String winner, String status) {
        this(gameId, winner, status, LocalDateTime.now());
    }
}
