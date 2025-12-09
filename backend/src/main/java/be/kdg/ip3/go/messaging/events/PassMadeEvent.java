package be.kdg.ip3.go.messaging.events;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class PassMadeEvent extends GameEvent {
    private final String gameId;
    private final String playerId;
    private final String playerColor;
    private final int consecutivePasses;
    private final boolean gameEnteredScoringPhase;

    public PassMadeEvent(String gameId, String playerId, String playerColor,
                         int consecutivePasses, boolean gameEnteredScoringPhase, LocalDateTime timestamp) {
        super("PASS_MADE", timestamp);
        this.gameId = gameId;
        this.playerId = playerId;
        this.playerColor = playerColor;
        this.consecutivePasses = consecutivePasses;
        this.gameEnteredScoringPhase = gameEnteredScoringPhase;
    }

    public PassMadeEvent(String gameId, String playerId, String playerColor, 
                         int consecutivePasses, boolean gameEnteredScoringPhase) {
        this(gameId, playerId, playerColor, consecutivePasses, gameEnteredScoringPhase, LocalDateTime.now());
    }
}
