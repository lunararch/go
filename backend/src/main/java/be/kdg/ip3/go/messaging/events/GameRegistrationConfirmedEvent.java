package be.kdg.ip3.go.messaging.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true) //TODO ook nakijken of dit moet
public class GameRegistrationConfirmedEvent {
    private String registrationId;
    private String gameId;
    private String status;
    private String message;
    private LocalDateTime timestamp;


    protected GameRegistrationConfirmedEvent() {
    } // For deserialization

    public GameRegistrationConfirmedEvent(String registrationId, String gameId, String status, String message, LocalDateTime timestamp) {
        this.registrationId = registrationId;
        this.gameId = gameId;
        this.status = status;
        this.message = message;
        this.timestamp = timestamp;
    }

    public static GameRegistrationConfirmedEvent success(String registrationId, String gameId) {
        return new GameRegistrationConfirmedEvent(
                registrationId,
                gameId,
                "SUCCESS",
                "Game registered successfully",
                LocalDateTime.now()
        );
    }

    public static GameRegistrationConfirmedEvent failure(String registrationId, String errorMessage) {
        return new GameRegistrationConfirmedEvent(
                registrationId,
                null,
                "FAILED",
                errorMessage,
                LocalDateTime.now()
        );
    }
}
