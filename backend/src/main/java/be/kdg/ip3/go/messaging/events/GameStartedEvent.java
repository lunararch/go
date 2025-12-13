package be.kdg.ip3.go.messaging.events;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class GameStartedEvent extends GameEvent {
    private String gameInstanceId;
    private String gameId;
    private String player1Id;
    private String player2Id;

    public GameStartedEvent() {
        super();
    }

    public GameStartedEvent(String gameInstanceId, String gameId, String player1Id, String player2Id, LocalDateTime timestamp) {
        super("GAME_STARTED", timestamp);
        this.gameInstanceId = gameInstanceId;
        this.gameId = gameId;
        this.player1Id = player1Id;
        this.player2Id = player2Id;
    }

    public GameStartedEvent(String gameInstanceId, String gameId, String player1Id, String player2Id) {
        this(gameInstanceId, gameId, player1Id, player2Id, LocalDateTime.now());
    }
}
