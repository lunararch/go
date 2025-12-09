package be.kdg.ip3.go.messaging.events;

import java.time.LocalDateTime;

public record GameRegistrationConfirmedEvent(
        String registrationId,
        String gameId,
        String status,
        String message,
        LocalDateTime timestamp
) {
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
