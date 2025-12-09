package be.kdg.ip3.go.messaging.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;

import java.time.LocalDateTime;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "messageType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = GameRegisteredMessage.class, name = "GAME_REGISTERED"),
        @JsonSubTypes.Type(value = GameStartedEvent.class, name = "GAME_STARTED"),
        @JsonSubTypes.Type(value = MoveMadeEvent.class, name = "MOVE_MADE"),
        @JsonSubTypes.Type(value = GameEndedMessage.class, name = "GAME_ENDED"),
        @JsonSubTypes.Type(value = PassMadeEvent.class, name = "PASS_MADE")
})
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public abstract class GameEvent {
    private String messageType;
    private LocalDateTime timestamp;

    protected GameEvent() {
    }

    protected GameEvent(String messageType, LocalDateTime timestamp) {
        this.messageType = messageType;
        this.timestamp = timestamp;
    }
}
