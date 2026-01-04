package be.kdg.ip3.go.application;

import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.AchievementAcquiredEvent;
import be.kdg.ip3.go.service.GameRegistrationService;
import be.kdg.ip3.go.shared.ProfileId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GoAchievementService Unit Tests")
class GoAchievementServiceUnitTest {

    private GoAchievementService achievementService;

    @Mock
    private GameEventPublisher eventPublisher;

    @Mock
    private GameRegistrationService registrationService;

    private GameId platformGameId;

    @BeforeEach
    void setUp() {
        platformGameId = GameId.of("go-platform");
        lenient().when(registrationService.getPlatformGameId()).thenReturn(platformGameId);
        achievementService = new GoAchievementService(eventPublisher, registrationService);
    }

    @Nested
    @DisplayName("First Stone Achievement")
    class FirstStoneAchievementTests {

        @Test
        @DisplayName("should award first stone achievement on first move")
        void shouldAwardFirstStoneAchievement() {
            // Given
            GoGame game = aGoGame().build();
            ProfileId playerId = aProfileId("player1");

            // When
            achievementService.checkAfterStonePlacement(game, playerId, 0, 0, 0);

            // Then
            ArgumentCaptor<AchievementAcquiredEvent> captor = ArgumentCaptor.forClass(AchievementAcquiredEvent.class);
            verify(eventPublisher).publishAchievementAcquired(captor.capture());
            
            AchievementAcquiredEvent event = captor.getValue();
            assertEquals("FIRST_STONE", event.getAchievementId());
            assertEquals(playerId.id(), event.getPlayerId());
        }
    }

    @Nested
    @DisplayName("Capture Achievements")
    class CaptureAchievementTests {

        @Test
        @DisplayName("should award stone capturer achievement when capturing first stone")
        void shouldAwardStoneCapturer() {
            // Given
            GoGame game = aGoGame().build();
            ProfileId playerId = aProfileId("player1");

            // When
            achievementService.checkAfterStonePlacement(game, playerId, 0, 0, 1);

            // Then
            ArgumentCaptor<AchievementAcquiredEvent> captor = ArgumentCaptor.forClass(AchievementAcquiredEvent.class);
            verify(eventPublisher, atLeast(2)).publishAchievementAcquired(captor.capture());
            
            boolean hasStoneCapturer = captor.getAllValues().stream()
                    .anyMatch(e -> e.getAchievementId().equals("STONE_CAPTURER"));
            assertTrue(hasStoneCapturer);
        }

        @Test
        @DisplayName("should award five captures achievement after 5 captures")
        void shouldAwardFiveCaptures() {
            // Given
            GoGame game = aGoGame().build();
            ProfileId playerId = aProfileId("player1");

            // When
            achievementService.checkAfterStonePlacement(game, playerId, 0, 0, 5);

            // Then
            ArgumentCaptor<AchievementAcquiredEvent> captor = ArgumentCaptor.forClass(AchievementAcquiredEvent.class);
            verify(eventPublisher, atLeast(1)).publishAchievementAcquired(captor.capture());
            
            boolean hasFiveCaptures = captor.getAllValues().stream()
                    .anyMatch(e -> e.getAchievementId().equals("FIVE_CAPTURES"));
            assertTrue(hasFiveCaptures);
        }

        @Test
        @DisplayName("should not award capture achievements when no stones captured")
        void shouldNotAwardCaptureAchievementsWhenNoCapturedStones() {
            // Given
            GoGame game = aGoGame().build();
            ProfileId playerId = aProfileId("player1");

            // When
            achievementService.checkAfterStonePlacement(game, playerId, 4, 4, 0);

            // Then
            ArgumentCaptor<AchievementAcquiredEvent> captor = ArgumentCaptor.forClass(AchievementAcquiredEvent.class);
            verify(eventPublisher, atLeast(1)).publishAchievementAcquired(captor.capture());
            
            boolean hasCaptureAchievement = captor.getAllValues().stream()
                    .anyMatch(e -> e.getAchievementId().equals("STONE_CAPTURER") ||
                                   e.getAchievementId().equals("FIVE_CAPTURES"));
            assertFalse(hasCaptureAchievement);
        }
    }

    @Nested
    @DisplayName("Corner Control Achievement")
    class CornerControlAchievementTests {

        @Test
        @DisplayName("should award corner control achievement after placing 4 corner stones")
        void shouldAwardCornerControl() {
            // Given
            GoGame game = aGoGame().withSmallBoard().build();
            ProfileId playerId = aProfileId("player1");
            int boardSize = game.getBoardSize();

            // When
            achievementService.checkAfterStonePlacement(game, playerId, 0, 0, 0);
            achievementService.checkAfterStonePlacement(game, playerId, 0, boardSize - 1, 0);
            achievementService.checkAfterStonePlacement(game, playerId, boardSize - 1, 0, 0);
            achievementService.checkAfterStonePlacement(game, playerId, boardSize - 1, boardSize - 1, 0);

            // Then
            ArgumentCaptor<AchievementAcquiredEvent> captor = ArgumentCaptor.forClass(AchievementAcquiredEvent.class);
            verify(eventPublisher, atLeast(1)).publishAchievementAcquired(captor.capture());
            
            boolean hasCornerControl = captor.getAllValues().stream()
                    .anyMatch(e -> e.getAchievementId().equals("CORNER_CONTROL"));
            assertTrue(hasCornerControl);
        }
    }

    @Nested
    @DisplayName("Patient Player Achievement")
    class PatientPlayerAchievementTests {

        @Test
        @DisplayName("should award patient player achievement on pass")
        void shouldAwardPatientPlayer() {
            // Given
            GoGame game = aGoGame().build();
            ProfileId playerId = aProfileId("player1");

            // When
            achievementService.checkAfterPass(game, playerId);

            // Then
            ArgumentCaptor<AchievementAcquiredEvent> captor = ArgumentCaptor.forClass(AchievementAcquiredEvent.class);
            verify(eventPublisher).publishAchievementAcquired(captor.capture());
            assertEquals("PATIENT_PLAYER", captor.getValue().getAchievementId());
        }
    }

    @Nested
    @DisplayName("Game End Achievements")
    class GameEndAchievementTests {

        @Test
        @DisplayName("should award victory achievement to winner")
        void shouldAwardVictoryAchievement() {
            // Given
            GoGame game = aGoGame().build();
            ProfileId playerId = aProfileId("player1");

            achievementService.checkAfterStonePlacement(game, playerId, 0, 0, 0);

            // When
            achievementService.checkAtGameEnd(game, playerId, 50, 45);

            // Then
            ArgumentCaptor<AchievementAcquiredEvent> captor = ArgumentCaptor.forClass(AchievementAcquiredEvent.class);
            verify(eventPublisher, atLeast(1)).publishAchievementAcquired(captor.capture());
            
            boolean hasVictory = captor.getAllValues().stream()
                    .anyMatch(e -> e.getAchievementId().equals("VICTORY") && 
                                   e.getPlayerId().equals(playerId.id()));
            assertTrue(hasVictory);
        }

        @Test
        @DisplayName("should award dominant victory for large score difference")
        void shouldAwardDominantVictory() {
            // Given
            GoGame game = aGoGame().build();
            ProfileId playerId = aProfileId("player1");

            achievementService.checkAfterStonePlacement(game, playerId, 0, 0, 0);

            // When
            achievementService.checkAtGameEnd(game, playerId, 75, 50);

            // Then
            ArgumentCaptor<AchievementAcquiredEvent> captor = ArgumentCaptor.forClass(AchievementAcquiredEvent.class);
            verify(eventPublisher, atLeast(1)).publishAchievementAcquired(captor.capture());
            
            boolean hasDominantVictory = captor.getAllValues().stream()
                    .anyMatch(e -> e.getAchievementId().equals("DOMINANT_VICTORY"));
            assertTrue(hasDominantVictory);
        }

        @Test
        @DisplayName("should award survivor achievement to all players at game end")
        void shouldAwardSurvivorAchievement() {
            // Given
            GoGame game = aGoGame().build();
            ProfileId player1 = aProfileId("player1");
            ProfileId player2 = aProfileId("player2");

            achievementService.checkAfterStonePlacement(game, player1, 0, 0, 0);
            achievementService.checkAfterStonePlacement(game, player2, 1, 1, 0);

            // When
            achievementService.checkAtGameEnd(game, player1, 50, 45);

            // Then
            ArgumentCaptor<AchievementAcquiredEvent> captor = ArgumentCaptor.forClass(AchievementAcquiredEvent.class);
            verify(eventPublisher, atLeast(1)).publishAchievementAcquired(captor.capture());
            
            long survivorCount = captor.getAllValues().stream()
                    .filter(e -> e.getAchievementId().equals("SURVIVOR"))
                    .count();
            assertEquals(2, survivorCount);
        }
    }
}
