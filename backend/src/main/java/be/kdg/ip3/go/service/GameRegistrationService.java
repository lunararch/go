package be.kdg.ip3.go.service;

import be.kdg.ip3.go.api.dto.AchievementDto;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.GameRegisteredMessage;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class GameRegistrationService {
    private static final Logger log = LoggerFactory.getLogger(GameRegistrationService.class);

    private final GameEventPublisher eventPublisher;
    private final AtomicBoolean isRegistered = new AtomicBoolean(false);
    private String registrationId;
    private String platformGameId;

    @Value("${game.frontend.url:http://localhost:5174}")
    private String frontendUrl;

    @Value("${game.registration.enabled:true}")
    private boolean registrationEnabled;

    public GameRegistrationService(GameEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @PostConstruct
    public void init() {
        if (registrationEnabled) {
            log.info("Game registration service initialized. Will attempt registration every 2 minutes until successful.");
            // Try registration immediately on startup
            attemptRegistration();
        } else {
            log.info("Game registration is disabled via configuration.");
        }
    }

    @Scheduled(fixedRate = 120000) // Every 2 minutes (120,000 ms)
    public void scheduledRegistration() {
        if (!registrationEnabled) {
            return;
        }

        if (!isRegistered.get()) {
            log.info("🔄 Registration not confirmed yet. Retrying...");
            attemptRegistration();
        } else {
            log.debug("✓ Game is registered. Platform GameID: {}", platformGameId);
        }
    }

    private void attemptRegistration() {
        try {
            if (registrationId == null) {
                registrationId = UUID.randomUUID().toString();
            }

            log.info("Attempting to register Go game with platform. Frontend URL: {}", frontendUrl);

            String pictureUrl = "https://upload.wikimedia.org/wikipedia/commons/2/2a/FloorGoban.JPG";
            List<AchievementDto> achievements = getGoAchievements();

            GameRegisteredMessage message = GameRegisteredMessage.create(
                    registrationId,
                    frontendUrl,
                    pictureUrl,
                    achievements
            );

            eventPublisher.publishGameRegistered(message);

            log.info("📤 Published game registration message. Waiting for confirmation... Registration ID: {}", registrationId);

        } catch (Exception e) {
            log.error("❌ Failed to publish registration message. Will retry in 2 minutes.", e);
            // Keep isRegistered as false so we retry
        }
    }

    public void confirmRegistration(String confirmedRegistrationId, String gameId) {
        if (registrationId != null && registrationId.equals(confirmedRegistrationId)) {
            isRegistered.set(true);
            platformGameId = gameId;
            log.info("✅ Game registration CONFIRMED! Platform GameID: {}", gameId);
        } else {
            log.warn("Received confirmation for unknown registration ID: {}", confirmedRegistrationId);
        }
    }

    public void markAsUnregistered() {
        isRegistered.set(false);
        platformGameId = null;
        log.warn("⚠️ Game marked as unregistered. Will resume registration attempts every 2 minutes.");
    }

    public boolean isRegistered() {
        return isRegistered.get();
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public String getPlatformGameId() {
        return platformGameId;
    }

    private List<AchievementDto> getGoAchievements() {
        return List.of(
                new AchievementDto("FIRST_CAPTURE", "Capture your first stone"),
                new AchievementDto("TERRITORY_BUILDER", "Control at least 30 points of territory"),
                new AchievementDto("QUICK_THINKER", "Make a move in under 10 seconds"),
                new AchievementDto("RESIGNED", "Resign from a game"),
                new AchievementDto("VICTORY", "Win a game"),
                new AchievementDto("LARGE_CAPTURE", "Capture 5 or more stones in one move"),
                new AchievementDto("PASS_MASTER", "Successfully pass and enter scoring phase"),
                new AchievementDto("CORNER_CONTROL", "Secure all four corners")
        );
    }
}
