package be.kdg.ip3.go.messaging.events;

import java.time.LocalDateTime;

public record PassMadeEvent(
        String gameId,
        String playerId,
        String playerColor,
        int consecutivePasses,
        boolean gameEnteredScoringPhase,
        LocalDateTime timestamp
) {
    public PassMadeEvent(String gameId, String playerId, String playerColor, 
                         int consecutivePasses, boolean gameEnteredScoringPhase) {
        this(gameId, playerId, playerColor, consecutivePasses, gameEnteredScoringPhase, LocalDateTime.now());
    }
}
