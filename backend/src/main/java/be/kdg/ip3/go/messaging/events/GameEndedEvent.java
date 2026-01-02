package be.kdg.ip3.go.messaging.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class GameEndedEvent {
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime timestamp;
    private String gameId;
    private String gameType;
    private String winnerId;
    private String loserId;
    private String result;

    public GameEndedEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public GameEndedEvent(String gameId, String winnerId, String loserId, String result) {
        this.gameId = gameId;
        this.gameType = "go";
        this.winnerId = winnerId;
        this.loserId = loserId;
        this.result = result;
        this.timestamp = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "GameEndedEvent{" +
                "gameId='" + gameId + '\'' +
                ", gameType='" + gameType + '\'' +
                ", winnerId='" + winnerId + '\'' +
                ", loserId='" + loserId + '\'' +
                ", result='" + result + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
