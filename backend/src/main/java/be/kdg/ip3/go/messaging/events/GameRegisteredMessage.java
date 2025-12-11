package be.kdg.ip3.go.messaging.events;

import be.kdg.ip3.go.api.dto.AchievementDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
public class GameRegisteredMessage extends GameEvent {
    private String registrationId;
    private String gameName;
    private String description;
    private String version;
    private String frontendUrl;
    private String pictureUrl;

    @JsonProperty("availableAchievements")
    private List<AchievementInfo> availableAchievements;

    public GameRegisteredMessage() {
        super();
        this.registrationId = UUID.randomUUID().toString();
    }

    public GameRegisteredMessage(String gameName, String description, String version,
                                 String frontendUrl, String pictureUrl, List<AchievementInfo> availableAchievements) {
        super("GAME_REGISTERED", LocalDateTime.now());
        this.registrationId = UUID.randomUUID().toString();
        this.gameName = gameName;
        this.description = description;
        this.version = version;
        this.frontendUrl = frontendUrl;
        this.pictureUrl = pictureUrl;
        this.availableAchievements = availableAchievements;
    }

    public static GameRegisteredMessage create(
            String registrationId,
            String gameName,
            String description,
            String version,
            String frontendUrl,
            String pictureUrl,
            List<AchievementDto> achievementDtos
    ) {
        List<AchievementInfo> achievements = achievementDtos.stream()
                .map(dto -> new AchievementInfo(dto.code(), dto.name(), dto.description()))
                .collect(Collectors.toList());

        GameRegisteredMessage message = new GameRegisteredMessage(
                gameName,
                description,
                version,
                frontendUrl,
                pictureUrl,
                achievements
        );
        message.setRegistrationId(registrationId);
        return message;
    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setVersion(String version) {
        this.version = version;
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
        private String name;
        private String description;

        public AchievementInfo() {
        }

        public AchievementInfo(String code, String name, String description) {
            this.code = code;
            this.name = name;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}
