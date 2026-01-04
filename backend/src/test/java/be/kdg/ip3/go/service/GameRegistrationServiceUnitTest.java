package be.kdg.ip3.go.service;

import be.kdg.ip3.go.application.AchievementLoader;
import be.kdg.ip3.go.application.RulesLoader;
import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GameRegistrationService Unit Tests")
class GameRegistrationServiceUnitTest {

    private GameRegistrationService registrationService;

    @Mock
    private GameEventPublisher eventPublisher;

    @Mock
    private AchievementLoader achievementLoader;

    @Mock
    private RulesLoader rulesLoader;

    @BeforeEach
    void setUp() {
        registrationService = new GameRegistrationService(eventPublisher, achievementLoader, rulesLoader);
        
        ReflectionTestUtils.setField(registrationService, "gameName", "Go");
        ReflectionTestUtils.setField(registrationService, "gameDescription", "Classic strategy board game");
        ReflectionTestUtils.setField(registrationService, "gameVersion", "1.0.0");
        ReflectionTestUtils.setField(registrationService, "gameSubdomain", "go");
        ReflectionTestUtils.setField(registrationService, "registrationEnabled", true);
    }

    @Nested
    @DisplayName("Platform Game ID")
    class PlatformGameIdTests {

        @Test
        @DisplayName("should return null platform game ID before registration")
        void shouldReturnNullPlatformGameIdBeforeRegistration() {
            // When
            GameId platformGameId = registrationService.getPlatformGameId();

            // Then
            assertNull(platformGameId);
        }

        @Test
        @DisplayName("should track registration status")
        void shouldTrackRegistrationStatus() {
            // Given
            
            // Then
            assertFalse(registrationService.getIsRegistered().get());
        }
    }

    @Nested
    @DisplayName("Frontend URL")
    class FrontendUrlTests {

        @Test
        @DisplayName("should return deployed URL when not in local development")
        void shouldReturnDeployedUrl() {
            // Given
            ReflectionTestUtils.setField(registrationService, "localDevelopment", null);

            // When
            String frontendUrl = registrationService.getFrontendUrl();

            // Then
            assertEquals("https://go.ip14.be", frontendUrl);
        }

        @Test
        @DisplayName("should return local URL in local development mode")
        void shouldReturnLocalUrl() {
            // Given
            ReflectionTestUtils.setField(registrationService, "localDevelopment", "true");

            // When
            String frontendUrl = registrationService.getFrontendUrl();

            // Then
            assertEquals("http://go.localhost", frontendUrl);
        }
    }

    @Nested
    @DisplayName("Game Properties")
    class GamePropertiesTests {

        @Test
        @DisplayName("should return configured game name")
        void shouldReturnGameName() {
            assertEquals("Go", registrationService.getGameName());
        }

        @Test
        @DisplayName("should return configured game description")
        void shouldReturnGameDescription() {
            assertEquals("Classic strategy board game", registrationService.getGameDescription());
        }

        @Test
        @DisplayName("should return configured game version")
        void shouldReturnGameVersion() {
            assertEquals("1.0.0", registrationService.getGameVersion());
        }

        @Test
        @DisplayName("should return configured game subdomain")
        void shouldReturnGameSubdomain() {
            assertEquals("go", registrationService.getGameSubdomain());
        }
    }
}
