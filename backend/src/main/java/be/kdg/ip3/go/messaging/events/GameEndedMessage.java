package be.kdg.ip3.go.messaging.events;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class GameEndedMessage extends GameEvent {
    private final String gameType = "go";
    private String gameId;
    private String gameInstanceId;
    private String winnerId;
    private String loserId;
    private String endReason;
    private String result;

    public GameEndedMessage() {
        super();
    }

    public GameEndedMessage(String gameInstanceId, String winnerId, String loserId, String endReason, LocalDateTime timestamp) {
        super("GAME_ENDED", timestamp);
        this.gameInstanceId = gameInstanceId;
        this.gameId = gameInstanceId;
        this.winnerId = winnerId;
        this.loserId = loserId;
        this.endReason = endReason;
        this.result = endReason;
    }

    public GameEndedMessage(String gameInstanceId, String winnerId, String loserId, String endReason) {
        this(gameInstanceId, winnerId, loserId, endReason, LocalDateTime.now());
    }

    public static GameEndedMessage win(String gameInstanceId, String winnerId, String loserId) {
        return new GameEndedMessage(gameInstanceId, winnerId, loserId, "win");
    }

    public static GameEndedMessage draw(String gameInstanceId, String player1Id, String player2Id) {
        return new GameEndedMessage(gameInstanceId, null, null, "draw");
    }

    public static GameEndedMessage resignation(String gameInstanceId, String winnerId, String resignedPlayerId) {
        return new GameEndedMessage(gameInstanceId, winnerId, resignedPlayerId, "resignation");
    }
}
