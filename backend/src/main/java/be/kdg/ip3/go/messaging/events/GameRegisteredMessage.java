package be.kdg.ip3.go.messaging.events;

import be.kdg.ip3.go.api.dto.AchievementDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public class GameRegisteredMessage extends GameEvent {
    private String registrationId;
    private String frontendUrl;
    private String pictureUrl;

    @JsonProperty("availableAchievements")
    private List<AchievementInfo> availableAchievements;

    public GameRegisteredMessage() {
        super();
    }

    public GameRegisteredMessage(String registrationId, String frontendUrl, String pictureUrl,
                                 List<AchievementInfo> availableAchievements) {
        super("GAME_REGISTERED", LocalDateTime.now());
        this.registrationId = registrationId;
        this.frontendUrl = frontendUrl;
        this.pictureUrl = pictureUrl;
        this.availableAchievements = availableAchievements;
    }

    public static GameRegisteredMessage create(
            String registrationId,
            String frontendUrl,
            String pictureUrl,
            List<AchievementDto> availableAchievements
    ) {
        List<AchievementInfo> achievements = availableAchievements.stream()
                .map(dto -> new AchievementInfo(dto.code(), dto.description()))
                .collect(Collectors.toList());

        return new GameRegisteredMessage(
                registrationId,
                frontendUrl,
                pictureUrl,
                achievements
        );


    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
    }

    public void setFrontendUrl(String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    public void setPictureUrl(String pictureUrl) {
        this.pictureUrl = pictureUrl;
    }

    public void setAvailableAchievements(List<AchievementInfo> availableAchievements) {
        this.availableAchievements = availableAchievements;
    }

    public static class AchievementInfo {
        private String code;
        private String description;

        public AchievementInfo() {
        }

        public AchievementInfo(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}
