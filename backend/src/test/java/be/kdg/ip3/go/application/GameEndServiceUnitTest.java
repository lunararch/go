package be.kdg.ip3.go.application;

import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.domain.scoring.ScoringResult;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.GameEndedEvent;
import be.kdg.ip3.go.shared.ProfileId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Set;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GameEndService Unit Tests")
class GameEndServiceUnitTest {

    private GameEndService gameEndService;

    @Mock
    private GameEventPublisher eventPublisher;

    @Mock
    private GoAchievementService achievementService;

    @BeforeEach
    void setUp() {
        gameEndService = new GameEndService(eventPublisher, achievementService);
    }

    private ScoringResult createScoringResult(double blackScore, double whiteScore) {
        StoneColor winner = blackScore > whiteScore ? StoneColor.BLACK : StoneColor.WHITE;
        return new ScoringResult(
                blackScore, whiteScore,
                (int) blackScore, (int) whiteScore,
                10, 10,
                0, 0,
                6.5,
                winner,
                Math.abs(blackScore - whiteScore),
                Set.of(), Set.of(), Set.of(), Map.of()
        );
    }

    private void transitionToScoringPhase(GoGame game) {
        game.passInternal();
        game.passInternal();
    }

    @Nested
    @DisplayName("Handle Game Finished")
    class HandleGameFinishedTests {

        @Test
        @DisplayName("should publish game ended event when black wins")
        void shouldPublishGameEndedEventWhenBlackWins() {
            // Given
            ProfileId blackPlayer = aProfileId("black");
            ProfileId whitePlayer = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(blackPlayer)
                    .withWhitePlayer(whitePlayer)
                    .build();
            transitionToScoringPhase(game);
            game.finalizeGame(GameStatus.BLACK_WON);
            
            ScoringResult scoringResult = createScoringResult(50.0, 45.5);

            // When
            gameEndService.handleGameFinished(game, scoringResult);

            // Then
            ArgumentCaptor<GameEndedEvent> captor = ArgumentCaptor.forClass(GameEndedEvent.class);
            verify(eventPublisher).publishGameEnded(captor.capture());
            
            GameEndedEvent event = captor.getValue();
            assertEquals(game.getGameId().id(), event.getGameId());
            assertEquals(blackPlayer.id(), event.getWinnerId());
            assertEquals("win", event.getResult());
        }

        @Test
        @DisplayName("should publish game ended event when white wins")
        void shouldPublishGameEndedEventWhenWhiteWins() {
            // Given
            ProfileId blackPlayer = aProfileId("black");
            ProfileId whitePlayer = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(blackPlayer)
                    .withWhitePlayer(whitePlayer)
                    .build();
            transitionToScoringPhase(game);
            game.finalizeGame(GameStatus.WHITE_WON);
            
            ScoringResult scoringResult = createScoringResult(45.0, 52.5);

            // When
            gameEndService.handleGameFinished(game, scoringResult);

            // Then
            ArgumentCaptor<GameEndedEvent> captor = ArgumentCaptor.forClass(GameEndedEvent.class);
            verify(eventPublisher).publishGameEnded(captor.capture());
            
            GameEndedEvent event = captor.getValue();
            assertEquals(whitePlayer.id(), event.getWinnerId());
            assertEquals("win", event.getResult());
        }

        @Test
        @DisplayName("should check achievements at game end")
        void shouldCheckAchievementsAtGameEnd() {
            // Given
            ProfileId blackPlayer = aProfileId("black");
            ProfileId whitePlayer = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(blackPlayer)
                    .withWhitePlayer(whitePlayer)
                    .build();
            transitionToScoringPhase(game);
            game.finalizeGame(GameStatus.BLACK_WON);
            
            ScoringResult scoringResult = createScoringResult(50.0, 45.5);

            // When
            gameEndService.handleGameFinished(game, scoringResult);

            // Then
            verify(achievementService).checkAtGameEnd(
                    any(GoGame.class),
                    any(ProfileId.class),
                    anyInt(),
                    anyInt()
            );
        }

        @Test
        @DisplayName("should not publish event when game is not finished")
        void shouldNotPublishEventWhenGameNotFinished() {
            // Given
            GoGame game = aGoGame().build();

            // When
            gameEndService.handleGameFinished(game, null);

            // Then
            verify(eventPublisher, never()).publishGameEnded(any());
        }

        @Test
        @DisplayName("should handle draw result")
        void shouldHandleDrawResult() {
            // Given
            GoGame game = aGoGame().build();
            transitionToScoringPhase(game);
            game.finalizeGame(GameStatus.DRAW);

            // When
            gameEndService.handleGameFinished(game, null);

            // Then
            ArgumentCaptor<GameEndedEvent> captor = ArgumentCaptor.forClass(GameEndedEvent.class);
            verify(eventPublisher).publishGameEnded(captor.capture());
            
            GameEndedEvent event = captor.getValue();
            assertEquals("draw", event.getResult());
            assertNull(event.getWinnerId());
        }
    }

    @Nested
    @DisplayName("Handle Resignation")
    class HandleResignationTests {

        @Test
        @DisplayName("should handle black resignation")
        void shouldHandleBlackResignation() {
            // Given
            ProfileId blackPlayer = aProfileId("black");
            ProfileId whitePlayer = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(blackPlayer)
                    .withWhitePlayer(whitePlayer)
                    .build();

            // When
            gameEndService.handleResignation(game, blackPlayer);

            // Then
            ArgumentCaptor<GameEndedEvent> captor = ArgumentCaptor.forClass(GameEndedEvent.class);
            verify(eventPublisher).publishGameEnded(captor.capture());
            
            GameEndedEvent event = captor.getValue();
            assertEquals(whitePlayer.id(), event.getWinnerId());
            assertEquals(blackPlayer.id(), event.getLoserId());
            assertEquals("resignation", event.getResult());
        }

        @Test
        @DisplayName("should handle white resignation")
        void shouldHandleWhiteResignation() {
            // Given
            ProfileId blackPlayer = aProfileId("black");
            ProfileId whitePlayer = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(blackPlayer)
                    .withWhitePlayer(whitePlayer)
                    .build();

            // When
            gameEndService.handleResignation(game, whitePlayer);

            // Then
            ArgumentCaptor<GameEndedEvent> captor = ArgumentCaptor.forClass(GameEndedEvent.class);
            verify(eventPublisher).publishGameEnded(captor.capture());
            
            GameEndedEvent event = captor.getValue();
            assertEquals(blackPlayer.id(), event.getWinnerId());
            assertEquals(whitePlayer.id(), event.getLoserId());
            assertEquals("resignation", event.getResult());
        }

        @Test
        @DisplayName("should publish game ended event on resignation")
        void shouldPublishGameEndedOnResignation() {
            // Given
            ProfileId blackPlayer = aProfileId("black");
            ProfileId whitePlayer = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(blackPlayer)
                    .withWhitePlayer(whitePlayer)
                    .build();

            // When
            gameEndService.handleResignation(game, blackPlayer);

            // Then
            verify(eventPublisher).publishGameEnded(any(GameEndedEvent.class));
        }
    }
}
