package be.kdg.ip3.go.messaging.events;

import be.kdg.ip3.go.api.dto.AchievementDto;

import java.time.LocalDateTime;
import java.util.List;

public record GameRegisteredMessage(
        String registrationId,
        String frontendUrl,
        String pictureUrl,
        List<AchievementDto> availableAchievements,
        String messageType,
        LocalDateTime timestamp
) {
    public static GameRegisteredMessage create(
            String registrationId,
            String frontendUrl,
            String pictureUrl,
            List<AchievementDto> availableAchievements
    ) {
        return new GameRegisteredMessage(
                registrationId,
                frontendUrl,
                pictureUrl,
                availableAchievements,
                "GAME_REGISTERED",
                LocalDateTime.now()
        );
    }
}
