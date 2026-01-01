package be.kdg.ip3.go.service;

import be.kdg.ip3.go.api.dto.AchievementDto;
import be.kdg.ip3.go.application.AchievementLoader;
import be.kdg.ip3.go.application.RulesLoader;
import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.GameRegisteredMessage;
import be.kdg.ip3.go.shared.RegistrationId;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@Getter
public class GameRegistrationService {
    private static final Logger log = LoggerFactory.getLogger(GameRegistrationService.class);

    private final GameEventPublisher eventPublisher;
    private final AchievementLoader achievementLoader;
    private final RulesLoader rulesLoader;
    private final AtomicBoolean isRegistered = new AtomicBoolean(false);
    private String registrationId;
    private GameId platformGameId;

    @Value("${game.name:Go}")
    private String gameName;

    @Value("${game.description:Classic strategy board game}")
    private String gameDescription;

    @Value("${game.version:1.0.0}")
    private String gameVersion;

    @Value("${game.subdomain:go}")
    private String gameSubdomain;

    @Value("${LOCAL_DEVELOPMENT:#{null}}")
    private String localDevelopment;

    @Value("${game.icon.url:}")
    private String gameIconUrl;

    @Value("${game.registration.enabled:true}")
    private boolean registrationEnabled;

    public GameRegistrationService(GameEventPublisher eventPublisher, AchievementLoader achievementLoader, RulesLoader rulesLoader) {
        this.eventPublisher = eventPublisher;
        this.achievementLoader = achievementLoader;
        this.rulesLoader = rulesLoader;
    }

    @PostConstruct
    public void init() {
        if (registrationEnabled) {
            log.info("Game registration service initialized. Will attempt registration every 2 minutes until successful.");
            log.info("🌐 Environment: {} (Frontend URL: {})", isLocalDevelopment() ? "LOCAL" : "DEPLOYED", getFrontendUrl());
            attemptRegistration();
        } else {
            log.info("Game registration is disabled via configuration.");
        }
    }

    private boolean isLocalDevelopment() {
        return localDevelopment != null && !localDevelopment.isBlank();
    }

    public String getFrontendUrl() {
        String domain = isLocalDevelopment() ? ".localhost" : ".ip14.be";
        String security = isLocalDevelopment() ? "http://" : "https://";
        return security + gameSubdomain + domain;
    }

    @Scheduled(fixedRate = 30000)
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
                registrationId = RegistrationId.generate().id();
            }

            String gameFrontendUrl = getFrontendUrl();
            log.info("Attempting to register Go game with platform. Frontend URL: {}", gameFrontendUrl);

            List<AchievementDto> achievements = achievementLoader.getAchievements();
            String rules = rulesLoader.getRules();

            GameRegisteredMessage message = GameRegisteredMessage.create(
                    RegistrationId.of(registrationId),
                    gameName,
                    gameDescription,
                    gameVersion,
                    gameFrontendUrl,
                    gameIconUrl,
                    achievements,
                    rules
            );

            eventPublisher.publishGameRegistered(message);

            log.info("📤 Published game registration message. Waiting for confirmation... Registration ID: {}", registrationId);

        } catch (Exception e) {
            log.error("❌ Failed to publish registration message. Will retry in 30 seconds.", e);
        }
    }

    public void confirmRegistration(String confirmedRegistrationId, GameId gameId) {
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
        log.warn("⚠️ Game marked as unregistered. Will resume registration attempts every 30 seconds.");
    }
}
