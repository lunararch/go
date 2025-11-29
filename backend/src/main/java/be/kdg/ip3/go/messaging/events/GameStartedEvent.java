package be.kdg.ip3.go.messaging.events;

import java.time.LocalDateTime;
import java.util.List;

public record GameStartedEvent(
        String gameId,
        List<String> playerIds,
        int boardSize,
        LocalDateTime timestamp
) {
    public GameStartedEvent(String gameId, List<String> playerIds, int boardSize) {
        this(gameId, playerIds, boardSize, LocalDateTime.now());
    }
}
