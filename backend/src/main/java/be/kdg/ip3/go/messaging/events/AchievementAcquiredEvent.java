package be.kdg.ip3.go.messaging.events;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class AchievementAcquiredEvent extends GameEvent {
    @JsonProperty("playerId")
    private String playerId;

    @JsonProperty("achievementId")
    private String achievementId;

    @JsonProperty("gameId")
    private String gameId;

    @JsonProperty("gameInstanceId")
    private String gameInstanceId;

    public AchievementAcquiredEvent() {
        super();
    }

    public AchievementAcquiredEvent(String playerId, String achievementId, String gameId, String gameInstanceId) {
        super("ACHIEVEMENT_ACQUIRED", LocalDateTime.now());
        this.playerId = playerId;
        this.achievementId = achievementId;
        this.gameId = gameId;
        this.gameInstanceId = gameInstanceId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getAchievementId() {
        return achievementId;
    }

    public void setAchievementId(String achievementId) {
        this.achievementId = achievementId;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getGameInstanceId() {
        return gameInstanceId;
    }

    public void setGameInstanceId(String gameInstanceId) {
        this.gameInstanceId = gameInstanceId;
    }
}
